alter table boxes
    add column weight_kg numeric(8, 3),
    add column length_cm            numeric(6, 2),
    add column width_cm             numeric(6, 2),
    add column height_cm            numeric(6, 2),
    add column volumetric_weight_kg numeric(12, 3),
    add column billable_weight_kg   numeric(12, 2),
    add column price_per_kg         numeric(12, 2),
    add column amount               numeric(14, 2),
    add column currency             VARCHAR(3),
    add column tariff_id            BIGINT references tariffs (id),
    add column measured_by          BIGINT references users (id),
    add column measured_at          TIMESTAMPTZ;

alter table boxes
    add constraint chk_boxes_measurement_complete check (
        (weight_kg is null and length_cm is null and width_cm is null and height_cm is null
            and volumetric_weight_kg is null and billable_weight_kg is null and price_per_kg is null
            and amount is null and currency is null and tariff_id is null
            and measured_by is null and measured_at is null)
            or
        (weight_kg is not null and length_cm is not null and width_cm is not null and height_cm is not null
            and volumetric_weight_kg is not null and billable_weight_kg is not null and price_per_kg is not null
            and amount is not null and currency is not null and tariff_id is not null
            and measured_by is not null and measured_at is not null)
        );

alter table boxes
    add constraint chk_boxes_measurement_limits check (
        weight_kg is null or (
            weight_kg > 0 and weight_kg <= 1000
                and length_cm > 0 and length_cm <= 400
                and width_cm > 0 and width_cm <= 400
                and height_cm > 0 and height_cm <= 400
                and amount >= 0
            )
        );

alter table boxes
    add constraint chk_boxes_currency check (
        currency is null or currency IN ('USD', 'RUB')
        );

alter table boxes
    add constraint chk_boxes_status_measurement check (
        (status = 'RECEIVED' and weight_kg is null)
            or (status = 'DELETED')
            or (status not IN ('RECEIVED', 'DELETED') and weight_kg is not null)
        ) NOT VALID;

create index idx_boxes_tariff_id ON boxes (tariff_id);