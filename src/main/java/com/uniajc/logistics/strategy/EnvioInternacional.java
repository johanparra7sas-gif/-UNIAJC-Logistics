
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public class EnvioInternacional implements EstrategiaEnvio {

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {

        return datos.tarifaZona()
                .add(datos.recargoArancelario());
    }
}
