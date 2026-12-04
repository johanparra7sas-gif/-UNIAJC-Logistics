
package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

import java.util.Objects;

public class CambiarDireccionCommand implements ComandoPedido {

    private final Pedido pedido;
    private final String nuevaDireccion;

    private String direccionAnterior;
    private boolean ejecutado;

    public CambiarDireccionCommand(
            Pedido pedido,
            String nuevaDireccion
    ) {
        this.pedido = Objects.requireNonNull(pedido);
        this.nuevaDireccion = Objects.requireNonNull(nuevaDireccion);
    }

    @Override
    public void ejecutar() {
        if (ejecutado) {
            throw new IllegalStateException(
                    "El comando ya fue ejecutado"
            );
        }

        direccionAnterior = pedido.destino();

        pedido.cambiarDestino(nuevaDireccion);

        ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new IllegalStateException(
                    "No se puede deshacer un comando no ejecutado"
            );
        }

        pedido.cambiarDestino(direccionAnterior);

        ejecutado = false;
    }
}

