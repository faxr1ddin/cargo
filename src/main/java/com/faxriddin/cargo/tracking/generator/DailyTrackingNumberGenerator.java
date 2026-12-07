package com.faxriddin.cargo.tracking.generator;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.tracking.TrackingNumbers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class DailyTrackingNumberGenerator implements TrackingNumberGenerator {

    private final DailyCounter dailyCounter;
    private final Clock clock;

    @Override
    public List<String> generate(int count) {
        if (count < 1) {
            throw new IllegalArgumentException("Count must be positive");
        }
        LocalDate today = LocalDate.now(clock);
        int last = dailyCounter.reserve(today, count);
        if (last > TrackingNumbers.MAX_COUNTER) {
            throw new BusinessException(ErrorCode.CONFLICT, "The daily limit of " + TrackingNumbers.MAX_COUNTER + " tracking number is reached");
        }
        return IntStream.rangeClosed(last - count + 1, last).mapToObj(counter -> TrackingNumbers.format(today, counter)).toList();
    }
}
