package com.portfolio.fintech.batch.proccessor;

import com.portfolio.fintech.core.models.Transaction;
import com.portfolio.fintech.core.rules.FraudRule;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class BatchProcessor {

    // Lista polimórfica puede contener TimeWindowRule, VelocityRule, SalamiAttack, etc.
    private final List<FraudRule> rules;

    // Recibimos los contadores atómicos desde el Executor para actualizarlos de forma segura
    private final AtomicInteger totalApproved;
    private final AtomicInteger totalRejected;

    // Función delegada para guardar en base de datos
    private final Consumer<List<Transaction>> chunkWriter;

    //Inyección de dependencias a través del constructor
    public BatchProcessor(List<FraudRule> rules, AtomicInteger totalApproved, AtomicInteger totalRejected, Consumer<List<Transaction>> chunkWriter) {
        this.rules = rules;
        this.totalApproved = totalApproved;
        this.totalRejected = totalRejected;
        this.chunkWriter = chunkWriter;
    }

    /*
    Este es el método que será llamado por el CHunkedBatchReader cada vez que tenga un lote chunk de 100 transacciones listo
     */
    public void processChunk(List<Transaction> chunk) {

        //Iteramos sobre cada transacción de lote de 100
        for (Transaction tx : chunk) {
            boolean isFraudulent = false;
            String violatedRuleName = "";

            // Evaluamos la transacción contra todas las reglas configuradas magia de polimorfismo
            for (FraudRule rule : rules) {
                //Aquí no se sabe qué regla especifica se está ejecutando
                //solo sabemos que todas cumplen el contrato evaluate
                if (rule.evaluate(tx)) {
                    isFraudulent = true;
                    violatedRuleName = rule.getRuleName();
                    break; // Si viola una regla ya no necesitamos evaluar las demás
                }
            }
            if (isFraudulent) {
                // Marcamos la transacción como rechazada
                tx.setStatus("REJECTED - " + violatedRuleName);

                //Actualizamos el contador atómico de forma segura
                totalRejected.incrementAndGet();

            }else {
                // Si sobrevivió a todas las reglas, es una transacción limpia
                tx.setStatus("APPROVED");
                totalApproved.incrementAndGet();
            }
        }
        // Una vez evaluadas las 100 transacciones, disparamos la función de guardado
        if (chunkWriter != null) {
            chunkWriter.accept(chunk);
        }
    }














}
