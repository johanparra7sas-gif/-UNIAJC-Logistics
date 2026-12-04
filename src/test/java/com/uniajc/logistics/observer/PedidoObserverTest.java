
package com.uniajc.logistics.observer;

import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.exception.TransicionEstadoException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PedidoObserverTest {

    private Pedido crearPedido() {
        return new Pedido(
                "PED-003",
                Map.of("Laptop", 1),
                new BigDecimal("1500000"),
                true,
                "Cali"
        );
    }

    @Test
    void debeNotificarCuandoElPedidoCambiaDeEstado() {
        Pedido pedido = crearPedido();

        List<EventoEstadoPedido> eventos = new ArrayList<>();

        pedido.registrarObservador(eventos::add);

        pedido.pagar();

        assertEquals(1, eventos.size());
        assertEquals("PED-003", eventos.get(0).idPedido());
        assertEquals("Pendiente", eventos.get(0).estadoAnterior());
        assertEquals("Pagado", eventos.get(0).estadoNuevo());
        assertNotNull(eventos.get(0).fechaHora());
    }

    @Test
    void debeNotificarCadaTransicionExitosa() {
        Pedido pedido = crearPedido();

        List<EventoEstadoPedido> eventos = new ArrayList<>();

        pedido.registrarObservador(eventos::add);

        pedido.pagar();
        pedido.iniciarPreparacion();
        pedido.enviar();
        pedido.entregar();

        assertEquals(4, eventos.size());
        assertEquals("Pagado", eventos.get(0).estadoNuevo());
        assertEquals("EnPreparacion", eventos.get(1).estadoNuevo());
        assertEquals("Enviado", eventos.get(2).estadoNuevo());
        assertEquals("Entregado", eventos.get(3).estadoNuevo());
    }

    @Test
    void noDebeNotificarTransicionesRechazadas() {
        Pedido pedido = crearPedido();

        List<EventoEstadoPedido> eventos = new ArrayList<>();

        pedido.registrarObservador(eventos::add);

        assertThrows(
                TransicionEstadoException.class,
                pedido::iniciarPreparacion
        );

        assertTrue(eventos.isEmpty());
        assertEquals("Pendiente", pedido.estado());
    }

    @Test
    void debePermitirEliminarObservador() {
        Pedido pedido = crearPedido();

        List<EventoEstadoPedido> eventos = new ArrayList<>();

        ObservadorPedido observador = eventos::add;

        pedido.registrarObservador(observador);
        pedido.eliminarObservador(observador);

        pedido.pagar();

        assertTrue(eventos.isEmpty());
    }

   
@Test
void bodegaSoloDebeReaccionarAlPago() {
    Pedido pedido = crearPedido();

    List<EventoEstadoPedido> eventosBodega =
            new ArrayList<>();

    ObservadorPago bodega = eventosBodega::add;

    pedido.registrarObservadorPago(bodega);

    pedido.pagar();
    pedido.iniciarPreparacion();
    pedido.enviar();

    assertEquals(1, eventosBodega.size());
    assertEquals(
            "Pagado",
            eventosBodega.get(0).estadoNuevo()
    );
}

}

