package com.jdriven.shoprr.domain.port.out;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public interface ExternalPricePort {

  Map<UUID, BigDecimal> getPrices();

}
