package com.uniajc.logistics.state;

public class EstadoEnviado implements EstadoPedido {

    @Override
    public String nombre() {
        return "Enviado";
    }

    @Override
    public EstadoPedido entregar() {
        return new EstadoEntregado();
    }
}
