
package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Pedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PedidoOcpTest {

    @Test
    void debePermitirAgregarNuevaEstrategiaSinModificarPedido() {

        Pedido pedido = new Pedido(
                "PED-OCP-001",
                Map.of("Laptop", 1),
                new BigDecimal("1500.00"),
                true,
                "Cali"
        );

        DatosEnvio datos = new DatosEnvio(
                new BigDecimal("2.5"),
                new BigDecimal("10.00"),
                new BigDecimal("3.00"),
                new BigDecimal("15.00"),
                "Nacional",
                new BigDecimal("30.00"),
                new BigDecimal("5.00")
        );

        pedido.seleccionarEstrategiaEnvio(
                new EnvioEconomico(),
                datos
        );

        assertEquals(
                0,
                new BigDecimal("15.500")
                        .compareTo(pedido.costoEnvio())
        );

        assertEquals(
                0,
                new BigDecimal("1515.500")
                        .compareTo(pedido.montoTotal())
        );
    }
}

