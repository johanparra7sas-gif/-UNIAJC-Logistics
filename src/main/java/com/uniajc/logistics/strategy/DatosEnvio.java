
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public record DatosEnvio(
        BigDecimal pesoKg,
        BigDecimal tarifaBase,
        BigDecimal costoPorKg,
        BigDecimal recargoPrioridad,
        String zonaGeografica,
        BigDecimal tarifaZona,
        BigDecimal recargoArancelario
) {
    public DatosEnvio {
        if (pesoKg == null || pesoKg.signum() <= 0) {
            throw new IllegalArgumentException(
                    "El peso debe ser mayor que cero"
            );
        }
    }
}
