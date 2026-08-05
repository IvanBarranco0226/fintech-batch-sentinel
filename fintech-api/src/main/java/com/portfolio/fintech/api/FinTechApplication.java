package com.portfolio.fintech.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {"com.portfolio.fintech.core.models"})
public class FinTechApplication {
    public static void main(String[] args) {
        System.out.println("Iniciando FinTech Batch Sentinel API...");
        SpringApplication.run(FinTechApplication.class, args);
    }
}
