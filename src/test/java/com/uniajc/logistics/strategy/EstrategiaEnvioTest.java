
package com.uniajc.logistics.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EstrategiaEnvioTest {

    private DatosEnvio crearDatosEnvio() {
        return new DatosEnvio(
                new BigDecimal("2.5"),
                new BigDecimal("10000"),
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                "Zona Norte",
                new BigDecimal("25000"),
                new BigDecimal("5000")
        );
    }

    @Test
    void envioEstandarDebeCalcularCostoCorrectamente() {
        EstrategiaEnvio estrategia = new EnvioEstandar();

        BigDecimal resultado =
                estrategia.calcularCosto(crearDatosEnvio());

        assertEquals(
                new BigDecimal("15000.0"),
                resultado
        );
    }

    @Test
    void envioExpressDebeCalcularCostoCorrectamente() {
        EstrategiaEnvio estrategia = new EnvioExpress();

        BigDecimal resultado =
                estrategia.calcularCosto(crearDatosEnvio());

        assertEquals(
                new BigDecimal("21000.0"),
                resultado
        );
    }

    @Test
    void envioInternacionalDebeCalcularCostoCorrectamente() {
        EstrategiaEnvio estrategia = new EnvioInternacional();

        BigDecimal resultado =
                estrategia.calcularCosto(crearDatosEnvio());

        assertEquals(
                new BigDecimal("30000"),
                resultado
        );
    }

    @Test
    void pesoDebeSerMayorQueCero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DatosEnvio(
                        BigDecimal.ZERO,
                        new BigDecimal("10000"),
                        new BigDecimal("2000"),
                        new BigDecimal("3000"),
                        "Zona Norte",
                        new BigDecimal("25000"),
                        new BigDecimal("5000")
                )
        );
    }
}

