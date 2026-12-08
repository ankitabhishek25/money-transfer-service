package com.example.moneytransfer.application.port.out;

import java.time.Instant;

public interface ClockPort {

    Instant now();
}
