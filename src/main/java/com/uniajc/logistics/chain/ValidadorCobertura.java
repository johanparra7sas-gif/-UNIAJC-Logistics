
package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

import java.util.Set;

public class ValidadorCobertura extends ValidadorPedido {

    private final Set<String> destinosCubiertos;

    public ValidadorCobertura(Set<String> destinosCubiertos) {
        this.destinosCubiertos = Set.copyOf(destinosCubiertos);
    }

    @Override
    protected ResultadoValidacion validarActual(Pedido pedido) {

        if (!destinosCubiertos.contains(pedido.destino())) {
            return ResultadoValidacion.rechazado(
                    "No existe cobertura logística para el destino: "
                            + pedido.destino()
            );
        }

        return ResultadoValidacion.éxito();
    }
}

