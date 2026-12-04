
package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

public abstract class ValidadorPedido {

    private ValidadorPedido siguiente;

    public ValidadorPedido establecerSiguiente(
            ValidadorPedido siguiente) {

        this.siguiente = siguiente;
        return siguiente;
    }

    public final ResultadoValidacion validar(Pedido pedido) {

        ResultadoValidacion resultado = validarActual(pedido);

        if (!resultado.aprobado()) {
            return resultado;
        }

        if (siguiente == null) {
            return ResultadoValidacion.éxito();
        }

        return siguiente.validar(pedido);
    }

    protected abstract ResultadoValidacion validarActual(
            Pedido pedido
    );
}


  