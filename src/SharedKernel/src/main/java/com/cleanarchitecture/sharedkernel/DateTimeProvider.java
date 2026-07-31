package com.cleanarchitecture.sharedkernel;

import java.time.Instant;

public interface DateTimeProvider {

    Instant now();
}
