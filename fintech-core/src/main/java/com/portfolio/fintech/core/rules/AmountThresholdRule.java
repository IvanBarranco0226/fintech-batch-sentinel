package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;

import java.math.BigDecimal;

public class AmountThresholdRule implements FraudRule{

    // El límite máximo permitido que inyectaremos al crear la regla
    private final BigDecimal thresholdLimit;
    public AmountThresholdRule(BigDecimal thresholdLimit) {
        this.thresholdLimit = thresholdLimit;
    }

    @Override
    public String getRuleName() {
        return "AMOUNT_LIMIT_VIOLATION";
    }

    @Override
    public boolean evaluate(Transaction tx) {
        /*
        El método comparteTo() devuelve:
        0 si son iguales
        -1 si el primer valor es menor
        1 si el primer valor es mayor

        retornamos true fraude si el monto de la transacción es MAYOR al limite
         */
        return tx.getAmount().compareTo(thresholdLimit) > 0;
    }
}
