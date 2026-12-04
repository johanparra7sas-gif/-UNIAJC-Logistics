
package com.uniajc.logistics.state;

public class EstadoPendiente implements EstadoPedido {

    @Override
    public String nombre() {
        return "Pendiente";
    }

    @Override
    public EstadoPedido pagar() {
        return new EstadoPagado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }

    @Override
    public void validarCambioEstrategia() {
        // El cambio de estrategia está permitido.
    }

    @Override
    public void validarModificacionPedido() {
        // La modificación del pedido está permitida.
    }
}
