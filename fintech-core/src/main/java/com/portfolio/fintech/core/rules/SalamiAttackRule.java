package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SalamiAttackRule implements FraudRule{
    private final Map<String, Integer> suspiciousTransactionCount;

    private final BigDecimal microLimit;

    public SalamiAttackRule() {
        this.suspiciousTransactionCount = new ConcurrentHashMap<>();
        this.microLimit = new BigDecimal("2.00");
    }

    @Override
    public String getRuleName(){
        return "SALAMI_ATTACK_VIOLATION";
    }

    @Override
    public boolean evaluate(Transaction currentTx) {
        String account = currentTx.getAccountNumber();
        BigDecimal monto = currentTx.getAmount();

        //Evaluar los montos donde se guarda en una variable booleana para que sea facil de leer
        // compareTo devuelve -1 si el monto es menor al microlimit
        boolean esMicroTransaccion = monto.compareTo(microLimit) < 0;

        if (esMicroTransaccion) {
            // cuantas transacciones lleva esta cuenta
            int conteoAnterior = suspiciousTransactionCount.getOrDefault(account, 0);

            // le sumamos 1 a lo que sea que tuviera
            int nuevoConteo = conteoAnterior + 1;

            // guardamos el nuevo numero
            suspiciousTransactionCount.put(account, nuevoConteo);

            // se pregunta si fueron mas de 3 el limite
            if (nuevoConteo >= 3) {
                return true; // es fraude
            }else {
                return false; // es micro transaccion pero aun no llega a 3
            }
        }else {
            suspiciousTransactionCount.put(account, 0);
            return false;
        }
    }

}
