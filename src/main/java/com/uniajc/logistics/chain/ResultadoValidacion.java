
package com.uniajc.logistics.chain;

public record ResultadoValidacion(
        boolean aprobado,
        String motivo
) {

   public static ResultadoValidacion éxito() {
        return new ResultadoValidacion(
                true,
                "Pedido aprobado en esta validación"
        );
    }

    public static ResultadoValidacion rechazado(String motivo) {
        return new ResultadoValidacion(false, motivo);
    }
}

