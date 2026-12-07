package com.faxriddin.cargo.tracking.generator;

import java.util.List;

public interface TrackingNumberGenerator {
    List<String> generate(int count);
}
