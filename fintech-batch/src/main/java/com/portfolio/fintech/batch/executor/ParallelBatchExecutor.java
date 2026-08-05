package com.portfolio.fintech.batch.executor;

import com.portfolio.fintech.batch.proccessor.BatchProcessor;
import com.portfolio.fintech.batch.reader.ChunkedBatchReader;
import com.portfolio.fintech.core.models.Transaction;
import com.portfolio.fintech.core.rules.FraudRule;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class ParallelBatchExecutor {

    // El "Director de orquesta" que administrará nuestros hilos
    private final ExecutorService executor;

    // Contadores Thread-Safe seguros para multihilo
    private final AtomicInteger totalProcessed;
    private final AtomicInteger totalApproved;
    private final AtomicInteger totalRejected;

    private final List<FraudRule> rules;

    private final Consumer<List<Transaction>> chunkWriter;

    public ParallelBatchExecutor(List<FraudRule>  rules, Consumer<List<Transaction>> chunkWriter) {
        //Configuramos un pool fijo de 4 trabajadores hilos
        this.executor = Executors.newFixedThreadPool(4);

        //Inicializamos los contadores atómicos en cero
        this.totalProcessed = new AtomicInteger(0);
        this.totalApproved = new AtomicInteger(0);
        this.totalRejected = new AtomicInteger(0);
        this.rules = rules;
        this.chunkWriter = chunkWriter;
    }

    // Este método recibirá una lista de archivos de diferentes sucursales y los asignará
    public void processFiles(List<File> files) {
        System.out.println("Iniciando procesamiento en paralelo de " + files.size() + " archivos....");

        for (File file : files) {
            // .submit() no ejecuta el código inmediatamente, lo manda a la "cola de trabajo"
            // de nuesros 4 hilos disponibles
            executor.submit(() -> {
                String threadName = Thread.currentThread().getName();
                System.out.println("El hilo [" + threadName + "] empezó a procesar: " + file.getName());

                // 1. Armamos el proccesador y le pasamos las reglas y los contadores
                BatchProcessor processor = new BatchProcessor(rules, totalApproved, totalRejected, chunkWriter);

                //2. Armamamos el lector y le pasamos el proccesador
                ChunkedBatchReader reader = new ChunkedBatchReader(processor);

                //3. Abrimos el archivo de forma segura y lo procesamos en lotes de 100
                // EL bloque try asegura que el archivo se cierre automáticamente al terminar
                try(BufferedReader br = new BufferedReader(new FileReader(file))) {
                    reader.proccessFileInChunks(br, 100);
                } catch (IOException e){
                    System.out.println("Error de lectura en Hilo [" + threadName + "]: para el archivo " + file.getName());
                }

                System.out.println("El hilo [" + threadName + "[ terminó con: " + file.getName());
            });
        }
    }

    // Método VITAL en concurrencia: Apagar el motor ordenadamente al terminar
    public  void shutdownExecutor() {
        executor.shutdown(); // ya no se aceptan más archivos nuevos
        try {
            //Esperamos hasta 1 minutor para que los hilos actuales terminen su trabajo
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }catch(InterruptedException e){
                executor.shutdownNow();
                Thread.currentThread().interrupt();
        }
        System.out.println("\n === RESUMEN GLOBAL DE LA AUDITORIA BANCARIA ====");
        System.out.println("Total procesados: "+ totalProcessed.get());
        System.out.println("Total aprobados: "+ totalApproved.get());
        System.out.println("Total rechazados: "+ totalRejected.get());
    }
}

