package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VelocityRule implements FraudRule{

    //Diccionario para recordar la última transacción de cada cuenta
    private final Map<String, Transaction> lastTransactionByAccount;
    //TIempo minimo permitido entre transacciones en segundos
    private final long minSecondsRequired;

    public VelocityRule(long minSecondsRequired) {
        this.minSecondsRequired = minSecondsRequired;
        this.lastTransactionByAccount = new ConcurrentHashMap<>();

    }

    @Override
    public String getRuleName() {
        return "HIGH_VELOCITY_VIOLATION";
    }

    @Override
    public boolean evaluate(Transaction currentTx) {
        String account = currentTx.getAccountNumber();

        //1. Buscamos si existe una transacción previa para esta cuenta
        Transaction lastTx =  lastTransactionByAccount.get(account);

        //2. Actualizamos el mapa con la transacción actual para futuras evaluaciones
        lastTransactionByAccount.put(account, currentTx);

        //3. SI hay una transacción previa, calculamos el tiempo transcurrido
        if (lastTx != null){
            //Duration.between() es clave en las pruebas técnicas de java 8+
            long secondsBetween = Math.abs(Duration.between(
                    lastTx.getTimestamp(),
                    currentTx.getTimestamp()
            ).getSeconds());

            //Si pasaron menos segundos de los requeridos, es un posible fraude
            if (secondsBetween < minSecondsRequired) {
                return true;
            }
        }
        // si es la primera vez que vemos la cuenta, o paso el tiempo suficiente, esta limpia
        return false;
    }












}
