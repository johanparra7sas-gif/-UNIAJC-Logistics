package com.uniajc.logistics.state;

public class EstadoPagado implements EstadoPedido {

    @Override
    public String nombre() {
        return "Pagado";
    }

    @Override
    public EstadoPedido iniciarPreparacion() {
        return new EstadoEnPreparacion();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }
}
