
package com.uniajc.logistics.observer;

import java.time.Instant;

public record EventoEstadoPedido(
        String idPedido,
        String estadoAnterior,
        String estadoNuevo,
        Instant fechaHora
) {
}

