package com.portfolio.fintech.api.controllers;

import com.portfolio.fintech.api.services.IntegrationService;
import org.hibernate.mapping.Collection;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.Collections;

@RestController
@RequestMapping("/api/v1/batch")
public class BatchController {

    private final IntegrationService integrationService;
    public BatchController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    //Endpoint POST que disparará todo nuestro motor
    @PostMapping("/execute")
    public ResponseEntity<String> executeBatchJob(){
        File testFile = new File("transacciones_prueba.csv");

        if (!testFile.exists()){
            return ResponseEntity.badRequest().body("Error: Crea el archivo 'transacciones_prueba.csv' en la raíz de tu proyecto primero ");
        }

        try {
            // Disparamos los hilos, las reglas polimórficas y el guardado en BD
            integrationService.runBatchProcess(Collections.singletonList(testFile));

            return ResponseEntity.ok().body("Proceso Batch completado exitosamente");
        } catch (Exception e){
            return ResponseEntity.internalServerError().body("Error ejecutando el lote " + e.getMessage());
        }
    }
}
