package com.faxriddin.cargo.pricing.calculator;

import com.faxriddin.cargo.pricing.dto.BoxMeasurements;
import com.faxriddin.cargo.pricing.dto.PriceResult;
import com.faxriddin.cargo.pricing.dto.TariffRates;

public interface PriceCalculator {
    PriceResult calculate(BoxMeasurements measurements, TariffRates rates);
}

