
package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

import java.util.Map;

public class ValidadorStock extends ValidadorPedido {

    private final Map<String, Integer> inventario;

    public ValidadorStock(Map<String, Integer> inventario) {
        this.inventario = Map.copyOf(inventario);
    }

    @Override
    protected ResultadoValidacion validarActual(Pedido pedido) {

        for (Map.Entry<String, Integer> producto
                : pedido.productos().entrySet()) {

            String nombre = producto.getKey();
            int cantidadSolicitada = producto.getValue();

            int cantidadDisponible = inventario.getOrDefault(
                    nombre, 0
            );

            if (cantidadDisponible < cantidadSolicitada) {
                return ResultadoValidacion.rechazado(
                        "Stock insuficiente para el producto: "
                                + nombre
                                + ". Solicitado: "
                                + cantidadSolicitada
                                + ", disponible: "
                                + cantidadDisponible
                );
            }
        }

        return ResultadoValidacion.éxito() ;
    }
}

