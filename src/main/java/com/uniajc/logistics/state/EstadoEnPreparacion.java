
package com.uniajc.logistics.state;

public class EstadoEnPreparacion implements EstadoPedido {

    @Override
    public String nombre() {
        return "EnPreparacion";
    }

    @Override
    public EstadoPedido enviar() {
        return new EstadoEnviado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }

    @Override
    public void validarModificacionPedido() {
        // La modificación está permitida antes del despacho.
    }
}
