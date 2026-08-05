package com.portfolio.fintech.core.rules;

import com.portfolio.fintech.core.models.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SalamiAttackRuleTest {

    private SalamiAttackRule rule;

    /*
    BeforeEach se ejecuta antes de cada prueba individual
    Esto asegura que cada test empiece con una libreta Map totalmente limpia
    evitando que los datos de una prueba contaminen a la otra
     */
    @BeforeEach
    public void setup() {
        rule = new SalamiAttackRule();
    }

    @Test
    public void testTransaccionNormal_NoEsFraude(){
        //1. preparamos una transaccion normal
        Transaction tx = new Transaction("1", "CUENTA-OBJETIVO", new BigDecimal("50.00"), LocalDateTime.now());
        //2. Evaluamos la transaccion
        boolean esFraude = rule.evaluate(tx);
        //3. Afirmamos que el resultado debe ser falso
        assertFalse(esFraude, "Una transacción normal debe disparar la alerta de Salami");
    }

    @Test
    public void testAtaqueSalami_SeDisparaALaTerceraMicroTransaccion() {
        //1. Preparamos tres micro-transacciones consecutinas
        Transaction tx1 = new Transaction("2", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());
        Transaction tx2 = new Transaction("3", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());
        Transaction tx3 = new Transaction("4", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());

        //2. Las dos primeras deben pasar desapercibidas false
        assertFalse(rule.evaluate(tx1), "La 1ra micro-transacción no debería bloquearse");
        assertFalse(rule.evaluate(tx2), "La 2da micro-transacción no debería bloquearse");

        //3. la tercera debe saltar la alarma de seguridad true
        assertTrue(rule.evaluate(tx3), "La 3ra micro-transacción consecutiva debe disparar fraude");
    }

    @Test
    public void testAtaqueSalami_SeRompeELPatronConTransaccionNormal() {
        //1. DOs micro-transacciones sospechosas
        Transaction tx1 = new Transaction("5", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());
        Transaction tx2 = new Transaction("6", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());

        //2. De pronto una transacción normal
        Transaction txNormal = new Transaction("7", "CUENTA-OJETIVO", new BigDecimal("25.00"), LocalDateTime.now());

        //3. Otra micro-transacción
        Transaction tx3 = new Transaction("8", "CUENTA-OJETIVO", new BigDecimal("1.00"), LocalDateTime.now());

        //Evaluamos el flujo
        rule.evaluate(tx1);
        rule.evaluate(tx2);
        rule.evaluate(txNormal);

        //Esta nueva micro-transacción será contada como la primera de una nueva racha
        //por lo tanto, no debe ser fraude todavía
        assertFalse(rule.evaluate(tx3), "El patrón se rompió, la nueva micro-transacción no debe ser fraude");
    }















}
