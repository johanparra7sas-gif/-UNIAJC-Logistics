
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public class EnvioExpress implements EstrategiaEnvio {

    private static final BigDecimal FACTOR_EXPRESS =
            new BigDecimal("1.8");

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {

        BigDecimal tarifaExpress = datos.tarifaBase()
                .multiply(FACTOR_EXPRESS);

        return tarifaExpress.add(datos.recargoPrioridad());
    }
}
