package com.faxriddin.cargo.tracking.generator;

import java.time.LocalDate;

public interface DailyCounter {
    int reserve(LocalDate day, int count);
}
