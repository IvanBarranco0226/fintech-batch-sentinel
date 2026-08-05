package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;

public interface FraudRule {

    //Devuelve el nombre de la regla para el registro de auditoria
    String getRuleName();

    /**
     * Evalua si una transacción viola la regla de negocio
     * @param transaction la transacción a evaluar
     * @return true si la transacción es fraudalenta o viola la regla , false si esta limpioa
     */
    boolean evaluate(Transaction transaction);
}
