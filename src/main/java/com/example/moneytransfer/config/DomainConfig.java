package com.example.moneytransfer.config;

import com.example.moneytransfer.domain.policy.TransferPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public TransferPolicy transferPolicy() {
        return new TransferPolicy();
    }
}
