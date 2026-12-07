package com.faxriddin.cargo.tracking.generator;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class JdbcDailyCounter implements DailyCounter {

    private static final String RESERVE_SQL = """
            INSERT INTO tracking_counters (counter_date, last_value)
            VALUES (?, ?)
            ON CONFLICT (counter_date)
            DO UPDATE SET last_value = tracking_counters.last_value + EXCLUDED.last_value
            RETURNING last_value
            """;

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int reserve(LocalDate day, int count) {
        Integer last = jdbcTemplate.queryForObject(RESERVE_SQL, Integer.class, Date.valueOf(day), count);
        return Objects.requireNonNull(last);
    }
}
