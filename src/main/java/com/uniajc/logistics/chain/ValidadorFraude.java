
package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

import java.math.BigDecimal;

public class ValidadorFraude extends ValidadorPedido {

    private final BigDecimal umbralSospechoso;

    public ValidadorFraude(BigDecimal umbralSospechoso) {

        if (umbralSospechoso == null
                || umbralSospechoso.signum() < 0) {
            throw new IllegalArgumentException(
                    "El umbral debe ser válido"
            );
        }

        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected ResultadoValidacion validarActual(Pedido pedido) {

        boolean montoSospechoso =
                pedido.montoTotal().compareTo(umbralSospechoso) > 0;

        if (montoSospechoso && !pedido.clienteConHistorial()) {
            return ResultadoValidacion.rechazado(
                    "Pedido rechazado por posible fraude: "
                            + "monto superior al umbral y cliente sin historial"
            );
        }

        return ResultadoValidacion.éxito();
    }
}

