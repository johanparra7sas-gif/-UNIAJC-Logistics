
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public class EnvioEstandar implements EstrategiaEnvio {

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {

        BigDecimal costoPeso = datos.costoPorKg()
                .multiply(datos.pesoKg());

        return datos.tarifaBase().add(costoPeso);
    }
}

