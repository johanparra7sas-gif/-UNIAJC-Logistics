
package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CadenaValidacionTest {

    private ValidadorPedido crearCadena() {

        ValidadorPedido stock = new ValidadorStock(
                Map.of(
                        "Laptop", 10,
                        "Mouse", 20
                )
        );

        stock.establecerSiguiente(
                new ValidadorFraude(
                        new BigDecimal("1000000")
                )
        ).establecerSiguiente(
                new ValidadorCobertura(
                        Set.of("Cali", "Bogota", "Medellin")
                )
        );

        return stock;
    }

    private Pedido crearPedido(
            String id,
            Map<String, Integer> productos,
            BigDecimal monto,
            boolean historial,
            String destino
    ) {
        return new Pedido(
                id,
                productos,
                monto,
                historial,
                destino
        );
    }

    @Test
    void debeAprobarPedidoCuandoTodasLasValidacionesSonCorrectas() {

        Pedido pedido = crearPedido(
                "PED-001",
                Map.of("Laptop", 2),
                new BigDecimal("800000"),
                true,
                "Cali"
        );

        ResultadoValidacion resultado =
                crearCadena().validar(pedido);

        assertTrue(resultado.aprobado());
    }

    @Test
    void debeRechazarPedidoCuandoNoHayStock() {

        Pedido pedido = crearPedido(
                "PED-002",
                Map.of("Laptop", 15),
                new BigDecimal("800000"),
                true,
                "Cali"
        );

        ResultadoValidacion resultado =
                crearCadena().validar(pedido);

        assertFalse(resultado.aprobado());
        assertTrue(resultado.motivo().contains("Stock insuficiente"));
    }

    @Test
    void debeRechazarPedidoPorPosibleFraude() {

        Pedido pedido = crearPedido(
                "PED-003",
                Map.of("Laptop", 2),
                new BigDecimal("1500000"),
                false,
                "Cali"
        );

        ResultadoValidacion resultado =
                crearCadena().validar(pedido);

        assertFalse(resultado.aprobado());
        assertTrue(resultado.motivo().contains("posible fraude"));
    }

    @Test
    void debeRechazarPedidoSinCoberturaLogistica() {

        Pedido pedido = crearPedido(
                "PED-004",
                Map.of("Mouse", 2),
                new BigDecimal("100000"),
                true,
                "Pasto"
        );

        ResultadoValidacion resultado =
                crearCadena().validar(pedido);

        assertFalse(resultado.aprobado());
        assertTrue(resultado.motivo().contains("No existe cobertura"));
    }

    @Test
    void debePermitirMontoAltoCuandoClienteTieneHistorial() {

        Pedido pedido = crearPedido(
                "PED-005",
                Map.of("Laptop", 2),
                new BigDecimal("1500000"),
                true,
                "Bogota"
        );

        ResultadoValidacion resultado =
                crearCadena().validar(pedido);

        assertTrue(resultado.aprobado());
    }
}

