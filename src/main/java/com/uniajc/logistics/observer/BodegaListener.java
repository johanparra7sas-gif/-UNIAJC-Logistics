
package com.uniajc.logistics.observer;

public class BodegaListener implements ObservadorPago {

    @Override
    public void pedidoPagado(EventoEstadoPedido evento) {

        System.out.println(
                "Bodega notificada: El pedido "
                        + evento.idPedido()
                        + " está pagado y puede prepararse."
        );
    }
}

