
package com.uniajc.logistics.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnvioEconomicoTest {

    @Test
    void debeCalcularCostoDelEnvioEconomico() {

        DatosEnvio datos = new DatosEnvio(
                new BigDecimal("2.5"),
                new BigDecimal("10.00"),
                new BigDecimal("3.00"),
                new BigDecimal("15.00"),
                "Nacional",
                new BigDecimal("30.00"),
                new BigDecimal("5.00")
        );

        EstrategiaEnvio estrategia = new EnvioEconomico();

        BigDecimal resultado = estrategia.calcularCosto(datos);

        BigDecimal esperado = new BigDecimal("15.500");

        assertEquals(0, esperado.compareTo(resultado));
    }
}

