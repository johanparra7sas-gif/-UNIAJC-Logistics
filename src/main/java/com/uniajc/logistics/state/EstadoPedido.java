
package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.TransicionEstadoException;

public interface EstadoPedido {

    String nombre();

    default EstadoPedido pagar() {
        throw transicionNoPermitida("pagar");
    }

    default EstadoPedido iniciarPreparacion() {
        throw transicionNoPermitida("iniciar preparación");
    }

    default EstadoPedido enviar() {
        throw transicionNoPermitida("enviar");
    }

    default EstadoPedido entregar() {
        throw transicionNoPermitida("entregar");
    }

    default EstadoPedido cancelar() {
        throw transicionNoPermitida("cancelar");
    }

    default void validarCambioEstrategia() {
        throw transicionNoPermitida("cambiar la estrategia de envío");
    }

    default void validarModificacionPedido() {
        throw transicionNoPermitida("modificar el pedido");
    }

    private TransicionEstadoException transicionNoPermitida(
            String operacion
    ) {
        return new TransicionEstadoException(
                "No se puede " + operacion
                        + " cuando el pedido está en estado "
                        + nombre()
        );
    }
}


