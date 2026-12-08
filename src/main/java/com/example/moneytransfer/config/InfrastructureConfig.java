package com.example.moneytransfer.config;

import com.example.moneytransfer.application.port.out.ClockPort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.UUID;

@Configuration
public class InfrastructureConfig {

    @Bean
    public ClockPort clockPort() {
        return Instant::now;
    }

    @Bean
    public IdGeneratorPort idGeneratorPort() {
        return new IdGeneratorPort() {
            @Override
            public String accountId() {
                return "ACC-" + UUID.randomUUID();
            }

            @Override
            public String transferId() {
                return "TR-" + UUID.randomUUID();
            }
        };
    }
}
