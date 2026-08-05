package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;

import java.time.LocalTime;

public class TimeWindowRule implements FraudRule {
    private final LocalTime startTime;
    private final LocalTime endTime;

    public TimeWindowRule(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public String getRuleName() {
        return "TIME_WINDOW_VIOLATION";
    }

    @Override
    public boolean evaluate(Transaction tx) {
        //Extraemos solo la hora de la trasacción
        LocalTime txTime = tx.getTimestamp().toLocalTime();

        //Retorna true para fraude si ocurre antes de abrir o después de cerrar
        return txTime.isBefore(startTime) || txTime.isAfter(endTime);
    }
}
