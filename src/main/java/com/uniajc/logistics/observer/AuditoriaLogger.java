
package com.uniajc.logistics.observer;

import java.time.format.DateTimeFormatter;

public class AuditoriaLogger implements ObservadorPedido {

    @Override
    public void actualizar(EventoEstadoPedido evento) {

        String fechaHora = DateTimeFormatter.ISO_INSTANT
                .format(evento.fechaHora());

        System.out.println(
                "AUDITORÍA | Pedido: "
                        + evento.idPedido()
                        + " | Estado anterior: "
                        + evento.estadoAnterior()
                        + " | Estado nuevo: "
                        + evento.estadoNuevo()
                        + " | Fecha: "
                        + fechaHora
        );
    }
}

