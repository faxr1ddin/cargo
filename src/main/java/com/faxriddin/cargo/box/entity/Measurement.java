package com.faxriddin.cargo.box.entity;

import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.pricing.dto.BoxMeasurements;
import com.faxriddin.cargo.pricing.dto.PriceResult;
import com.faxriddin.cargo.tariff.entity.Tariff;
import com.faxriddin.cargo.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Measurement {

    @Column(name = "weight_kg", precision = 8, scale = 3)
    private BigDecimal weightKg;

    @Column(name = "length_cm", precision = 6, scale = 2)
    private BigDecimal lengthCm;

    @Column(name = "width_cm", precision = 6, scale = 2)
    private BigDecimal widthCm;

    @Column(name = "height_cm", precision = 6, scale = 2)
    private BigDecimal heightCm;

    @Column(name = "volumetric_weight_kg", precision = 12, scale = 3)
    private BigDecimal volumetricWeightKg;

    @Column(name = "billable_weight_kg", precision = 12, scale = 2)
    private BigDecimal billableWeightKg;

    @Column(name = "price_per_kg", precision = 12, scale = 2)
    private BigDecimal pricePerKg;

    @Column(name = "amount", precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3)
    private CurrencyCode currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tariff_id")
    private Tariff tariff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measured_by")
    private User measuredBy;

    @Column(name = "measured_at")
    private Instant measuredAt;

    public static Measurement of(BoxMeasurements input, PriceResult price, CurrencyCode currency, Tariff tariff, User measuredBy, Instant measuredAt) {
        Measurement measurement = new Measurement();
        measurement.weightKg = input.weightKg();
        measurement.lengthCm = input.lengthCm();
        measurement.widthCm = input.widthCm();
        measurement.heightCm = input.heightCm();
        measurement.volumetricWeightKg = price.volumetricWeightKg();
        measurement.billableWeightKg = price.billableWeightKg();
        measurement.pricePerKg = price.pricePerKg();
        measurement.amount = price.amount();
        measurement.currency = currency;
        measurement.tariff = tariff;
        measurement.measuredBy = measuredBy;
        measurement.measuredAt = measuredAt;
        return measurement;
    }
}
