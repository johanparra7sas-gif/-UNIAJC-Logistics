
package com.uniajc.logistics.strategy;

import java.math.BigDecimal;

public interface EstrategiaEnvio {

    BigDecimal calcularCosto(DatosEnvio datos);
}

