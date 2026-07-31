package com.cleanarchitecture.infrastructure.time;

import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
class SystemDateTimeProvider implements DateTimeProvider {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
