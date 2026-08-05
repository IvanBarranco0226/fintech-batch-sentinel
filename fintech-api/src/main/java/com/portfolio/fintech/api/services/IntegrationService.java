package com.portfolio.fintech.api.services;

import com.portfolio.fintech.api.repositories.TransactionRepository;
import com.portfolio.fintech.batch.executor.ParallelBatchExecutor;
import com.portfolio.fintech.core.models.Transaction;
import com.portfolio.fintech.core.rules.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Service
public class IntegrationService {

    //Dependencia de Base de Datos inyectada automáticamente por Spring
    private final TransactionRepository transactionRepository;

    public IntegrationService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void runBatchProcess(List<File> files) {

        //1. Configuramos nuestras reglas de negocio usando polimorfismo puro
        List<FraudRule> rules = Arrays.asList(
                new TimeWindowRule(LocalTime.of(8, 0), LocalTime.of(18, 0)),
                new AmountThresholdRule(new BigDecimal("10000.00")),
                new VelocityRule(30L),
                new SalamiAttackRule()
        );
        // 2. Definimos el callback de persistencia
        Consumer<List<Transaction>> chunkWriter = (chunk) -> {
            // saveAll guarda la lista entera de golpe
            // Altamente eficiente para bases de datos relacionales
            transactionRepository.saveAll(chunk);
            System.out.println("Persistidos " + chunk.size() + " registros en PostgreSQL");
        };
        // 3. Inicializamos nuestro motor de hilos inyectadole dependencias
        ParallelBatchExecutor executor = new ParallelBatchExecutor(rules, chunkWriter);

        //4. Disparamos el procesamiento de los archivos
        executor.processFiles(files);

        //5. Apagamos el motor ordenadament al finalizar
        executor.shutdownExecutor();
    }
}
