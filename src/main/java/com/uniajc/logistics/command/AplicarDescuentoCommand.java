
package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

import java.math.BigDecimal;
import java.util.Objects;

public class AplicarDescuentoCommand implements ComandoPedido {

    private final Pedido pedido;
    private final BigDecimal descuento;

    private BigDecimal montoAnterior;
    private boolean ejecutado;

    public AplicarDescuentoCommand(
            Pedido pedido,
            BigDecimal descuento
    ) {
        this.pedido = Objects.requireNonNull(pedido);
        this.descuento = Objects.requireNonNull(descuento);
    }

    @Override
    public void ejecutar() {
        if (ejecutado) {
            throw new IllegalStateException(
                    "El comando ya fue ejecutado"
            );
        }

        montoAnterior = pedido.montoTotal();

        pedido.aplicarDescuento(descuento);

        ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new IllegalStateException(
                    "No se puede deshacer un comando no ejecutado"
            );
        }

        pedido.restaurarMontoTotal(montoAnterior);

        ejecutado = false;
    }
}

