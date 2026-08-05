package com.portfolio.fintech.batch.reader;

import com.portfolio.fintech.batch.proccessor.BatchProcessor;
import com.portfolio.fintech.core.models.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ChunkedBatchReader {

    private final BatchProcessor batchProcessor;

    public ChunkedBatchReader(BatchProcessor batchProcessor) {
        this.batchProcessor = batchProcessor;
    }

    //Extraemos lotes chunks para no desbordar la RAM
    public void proccessFileInChunks(BufferedReader reader, int chunkSize) throws IOException {
        String line;
        List<Transaction> chunk = new ArrayList<>(chunkSize);
        int lineCounter = 0;

        //Bucle while clásico para leer línea por línea hasta que el archivo termine null
        while ((line = reader.readLine()) != null) {
            lineCounter++;

            // Ignoramos lineas vacías o comentarios (que en los archivos bancarios suelen empezar con #)
            if (line.trim().isEmpty() || line.startsWith("#")){
                continue;
            }
            // aquí convertiremos la línea de texto a un objeto Transaction
            Transaction tx = parseLineToTransaction(line);
            if (tx != null) {
                chunk.add(tx);
            }

            // Cuando nuestra lista llega al tamaño del chunk ej 100, la procesamos
            if (chunk.size() == chunkSize) {
                batchProcessor.processChunk(chunk);
                chunk.clear(); // vaciamos la lista para liberar RAM para el siguiente
            }
        }

        // Al terminar el bucle, si quedaron registros huérfanos
        if (!chunk.isEmpty()) {
            batchProcessor.processChunk(chunk);
        }
        System.out.println("Archivo procesado totalmente. Líneas leídas: " + lineCounter);
    }
    // Método que convierte una linea CSV en un objeto Transaction
    private Transaction parseLineToTransaction(String line) {
        try {
            //Dividimos la linea por comas.
            //Ejemplo esperado ID, CUENTA, MONTO, FECHA_HORA
            String[] data = line.split(",");

            //si la linea no tiene exactamente 4 datos, está corrupta y la saltamos
            if (data.length != 4) {
                System.err.println("Línea malformada, saltando: " + line);
                return null;
            }

            String id = data[0].trim();
            String accountNumber = data[1].trim();

            //COnvertimos el texto del monto a BigDecimal
            java.math.BigDecimal amount = new java.math.BigDecimal(data[2].trim());

            //Convertimos el texto de la fecha a LocalDateTime
            java.time.LocalDateTime timestamp = java.time.LocalDateTime.parse(data[3].trim());

            return new Transaction(id, accountNumber, amount, timestamp);
        } catch (Exception e) {
            // Si ocurre un error, atrapamos la exepción
            //para que el programa no colapse y simplemente reportamos el error
            System.err.println("Error procesando linea: " + line + " - " + e.getMessage());
            return null;
        }
    }

    // Método simulado: Aquí llamaremos a nuestro motor de reglas FRAUDERULE
    private void proccessChunk(List<Transaction> chunk) {
        System.out.println("Proccesando lote de " + chunk.size() + " trasacciones...");
    }
}
