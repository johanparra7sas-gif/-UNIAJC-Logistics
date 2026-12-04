
package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.TransicionEstadoException;
import com.uniajc.logistics.model.Pedido;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PedidoStateTest {

    private Pedido crearPedido() {
        return new Pedido(
                "PED-001",
                Map.of("Laptop", 2),
                new BigDecimal("2500000"),
                true,
                "Cali"
        );
    }

    @Test
    void pedidoDebeIniciarComoPendiente() {
        Pedido pedido = crearPedido();

        assertEquals("Pendiente", pedido.estado());
    }

    @Test
    void pedidoDebeCompletarTransicionesCorrectamente() {
        Pedido pedido = crearPedido();

        pedido.pagar();
        assertEquals("Pagado", pedido.estado());

        pedido.iniciarPreparacion();
        assertEquals("EnPreparacion", pedido.estado());

        pedido.enviar();
        assertEquals("Enviado", pedido.estado());

        pedido.entregar();
        assertEquals("Entregado", pedido.estado());
    }

    @Test
    void pedidoPendientePuedeCancelarse() {
        Pedido pedido = crearPedido();

        pedido.cancelar();

        assertEquals("Cancelado", pedido.estado());
    }

    @Test
    void pedidoPagadoPuedeCancelarse() {
        Pedido pedido = crearPedido();

        pedido.pagar();
        pedido.cancelar();

        assertEquals("Cancelado", pedido.estado());
    }

    @Test
    void pedidoEnPreparacionPuedeCancelarse() {
        Pedido pedido = crearPedido();

        pedido.pagar();
        pedido.iniciarPreparacion();
        pedido.cancelar();

        assertEquals("Cancelado", pedido.estado());
    }

    @Test
    void pedidoEnviadoNoPuedeCancelarse() {
        Pedido pedido = crearPedido();

        pedido.pagar();
        pedido.iniciarPreparacion();
        pedido.enviar();

        assertThrows(
                TransicionEstadoException.class,
                pedido::cancelar
        );

        assertEquals("Enviado", pedido.estado());
    }

    @Test
    void pedidoNoPuedeIniciarPreparacionSinPagar() {
        Pedido pedido = crearPedido();

        assertThrows(
                TransicionEstadoException.class,
                pedido::iniciarPreparacion
        );

        assertEquals("Pendiente", pedido.estado());
    }

    @Test
    void pedidoEntregadoNoPuedeCambiarDeEstado() {
        Pedido pedido = crearPedido();

        pedido.pagar();
        pedido.iniciarPreparacion();
        pedido.enviar();
        pedido.entregar();

        assertThrows(
                TransicionEstadoException.class,
                pedido::cancelar
        );

        assertThrows(
                TransicionEstadoException.class,
                pedido::pagar
        );

        assertEquals("Entregado", pedido.estado());
    }

    @Test
    void pedidoCanceladoNoPuedeCambiarDeEstado() {
        Pedido pedido = crearPedido();

        pedido.cancelar();

        assertThrows(
                TransicionEstadoException.class,
                pedido::pagar
        );

        assertEquals("Cancelado", pedido.estado());
    }
}
