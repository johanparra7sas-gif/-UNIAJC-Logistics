
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public class EnvioEconomico implements EstrategiaEnvio {

    private static final BigDecimal FACTOR_ECONOMICO =
            new BigDecimal("0.8");

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {

        BigDecimal tarifaReducida = datos.tarifaBase()
                .multiply(FACTOR_ECONOMICO);

        BigDecimal costoPeso = datos.costoPorKg()
                .multiply(datos.pesoKg());

        return tarifaReducida.add(costoPeso);
    }
}

