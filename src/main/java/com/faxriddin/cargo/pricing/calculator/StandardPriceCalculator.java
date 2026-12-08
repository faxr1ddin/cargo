package com.faxriddin.cargo.pricing.calculator;

import com.faxriddin.cargo.pricing.dto.BoxMeasurements;
import com.faxriddin.cargo.pricing.dto.PriceResult;
import com.faxriddin.cargo.pricing.dto.TariffRates;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class StandardPriceCalculator implements PriceCalculator {

    private static final BigDecimal STEP = new BigDecimal("0.05");
    private static final BigDecimal STEPS_PER_KG = BigDecimal.valueOf(20);

    @Override
    public PriceResult calculate(BoxMeasurements measurements, TariffRates rates) {
        BigDecimal volumeCm3 = measurements.lengthCm().multiply(measurements.widthCm()).multiply(measurements.heightCm());
        BigDecimal divisor = BigDecimal.valueOf(rates.volumetricDivisor());

        BigDecimal realSteps = measurements.weightKg().multiply(STEPS_PER_KG).setScale(0, RoundingMode.CEILING);
        BigDecimal volumetricSteps = volumeCm3.multiply(STEPS_PER_KG).divide(divisor, 0, RoundingMode.CEILING);
        BigDecimal minimumSteps = rates.minBillableWeight().multiply(STEPS_PER_KG).setScale(0, RoundingMode.CEILING);

        BigDecimal billableSteps = realSteps.max(volumetricSteps).max(minimumSteps);
        BigDecimal billableWeight = billableSteps.multiply(STEP);

        BigDecimal volumetricWeight = volumeCm3.divide(divisor, 3, RoundingMode.HALF_UP);
        BigDecimal amount = billableWeight.multiply(rates.pricePerKg()).setScale(2, RoundingMode.HALF_UP);

        return new PriceResult(volumetricWeight, billableWeight, rates.pricePerKg(), amount);
    }
}