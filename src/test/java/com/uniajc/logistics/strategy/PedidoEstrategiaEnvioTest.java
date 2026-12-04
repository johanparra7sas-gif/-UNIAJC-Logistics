
package com.uniajc.logistics.strategy;

import com.uniajc.logistics.exception.TransicionEstadoException;
import com.uniajc.logistics.model.Pedido;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PedidoEstrategiaEnvioTest {

    private Pedido crearPedido() {
        return new Pedido(
                "PED-002",
                Map.of("Laptop", 2),
                new BigDecimal("2500000"),
                true,
                "Cali"
        );
    }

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
    void pedidoDebeSumarCostoDeEnvioEstandar() {
        Pedido pedido = crearPedido();

        pedido.seleccionarEstrategiaEnvio(
                new EnvioEstandar(),
                crearDatosEnvio()
        );

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("2515000")
                )
        );
    }

    @Test
    void pedidoDebePermitirCambiarEstrategiaYRecalcularTotal() {
        Pedido pedido = crearPedido();

        pedido.seleccionarEstrategiaEnvio(
                new EnvioEstandar(),
                crearDatosEnvio()
        );

        pedido.seleccionarEstrategiaEnvio(
                new EnvioExpress(),
                crearDatosEnvio()
        );

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("2521000")
                )
        );
    }

    @Test
    void pedidoDebePermitirEstrategiaInternacional() {
        Pedido pedido = crearPedido();

        pedido.seleccionarEstrategiaEnvio(
                new EnvioInternacional(),
                crearDatosEnvio()
        );

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("2530000")
                )
        );
    }

    @Test
    void pedidoNoDebePermitirCambiarEstrategiaDespuesDePagar() {
        Pedido pedido = crearPedido();

        pedido.seleccionarEstrategiaEnvio(
                new EnvioEstandar(),
                crearDatosEnvio()
        );

        pedido.pagar();

        assertThrows(
                TransicionEstadoException.class,
                () -> pedido.seleccionarEstrategiaEnvio(
                        new EnvioExpress(),
                        crearDatosEnvio()
                )
        );

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("2515000")
                )
        );

        assertEquals("Pagado", pedido.estado());
    }
}
