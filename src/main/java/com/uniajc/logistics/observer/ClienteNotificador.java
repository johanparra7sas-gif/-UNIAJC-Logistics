
package com.uniajc.logistics.observer;

public class ClienteNotificador implements ObservadorPedido {

    @Override
    public void actualizar(EventoEstadoPedido evento) {

        System.out.println(
                "Notificación al cliente: El pedido "
                        + evento.idPedido()
                        + " cambió de "
                        + evento.estadoAnterior()
                        + " a "
                        + evento.estadoNuevo()
        );
    }
}
