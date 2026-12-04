
package com.uniajc.logistics.command;

import com.uniajc.logistics.exception.TransicionEstadoException;
import com.uniajc.logistics.model.Pedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PedidoCommandTest {

    private Pedido crearPedido() {
        return new Pedido(
                "PED-004",
                Map.of("Laptop", 1),
                new BigDecimal("100000"),
                true,
                "Cali"
        );
    }

    private void enviarPedido(Pedido pedido) {
        pedido.pagar();
        pedido.iniciarPreparacion();
        pedido.enviar();
    }

    @Test
    void aplicarDescuentoReduceMontoTotal() {
        Pedido pedido = crearPedido();

        AplicarDescuentoCommand comando =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("10000")
                );

        comando.ejecutar();

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("90000")
                )
        );
    }

    @Test
    void undoDescuentoRestauraMontoOriginal() {
        Pedido pedido = crearPedido();

        AplicarDescuentoCommand comando =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("10000")
                );

        comando.ejecutar();
        comando.undo();

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("100000")
                )
        );
    }

    @Test
    void cambiarDireccionActualizaDestino() {
        Pedido pedido = crearPedido();

        CambiarDireccionCommand comando =
                new CambiarDireccionCommand(
                        pedido,
                        "Bogota"
                );

        comando.ejecutar();

        assertEquals("Bogota", pedido.destino());
    }

    @Test
    void undoDireccionRestauraDestinoOriginal() {
        Pedido pedido = crearPedido();

        CambiarDireccionCommand comando =
                new CambiarDireccionCommand(
                        pedido,
                        "Bogota"
                );

        comando.ejecutar();
        comando.undo();

        assertEquals("Cali", pedido.destino());
    }

    @Test
    void noPermiteModificarPedidoEnviado() {
        Pedido pedido = crearPedido();
        enviarPedido(pedido);

        AplicarDescuentoCommand descuento =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("10000")
                );

        CambiarDireccionCommand direccion =
                new CambiarDireccionCommand(
                        pedido,
                        "Bogota"
                );

        assertThrows(
                TransicionEstadoException.class,
                descuento::ejecutar
        );

        assertThrows(
                TransicionEstadoException.class,
                direccion::ejecutar
        );
    }

    @Test
    void noPermiteDeshacerComandosDespuesDeEnviarPedido() {
        Pedido pedido = crearPedido();

        AplicarDescuentoCommand descuento =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("10000")
                );

        CambiarDireccionCommand direccion =
                new CambiarDireccionCommand(
                        pedido,
                        "Bogota"
                );

        descuento.ejecutar();
        direccion.ejecutar();

        enviarPedido(pedido);

        assertThrows(
                TransicionEstadoException.class,
                descuento::undo
        );

        assertThrows(
                TransicionEstadoException.class,
                direccion::undo
        );
    }

    @Test
    void noPermiteDescuentosInvalidos() {
        Pedido pedido = crearPedido();

        AplicarDescuentoCommand descuentoMayor =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("150000")
                );

        AplicarDescuentoCommand descuentoCero =
                new AplicarDescuentoCommand(
                        pedido,
                        BigDecimal.ZERO
                );

        assertThrows(
                IllegalArgumentException.class,
                descuentoMayor::ejecutar
        );

        assertThrows(
                IllegalArgumentException.class,
                descuentoCero::ejecutar
        );

        assertEquals(
                0,
                pedido.montoTotal().compareTo(
                        new BigDecimal("100000")
                )
        );
    }

    @Test
    void controlaEjecucionYDeshacerDeComandos() {
        Pedido pedido = crearPedido();

        AplicarDescuentoCommand comando =
                new AplicarDescuentoCommand(
                        pedido,
                        new BigDecimal("10000")
                );

        assertThrows(
                IllegalStateException.class,
                comando::undo
        );

        comando.ejecutar();

        assertThrows(
                IllegalStateException.class,
                comando::ejecutar
        );

        comando.undo();

        assertThrows(
                IllegalStateException.class,
                comando::undo
        );
    }
}

