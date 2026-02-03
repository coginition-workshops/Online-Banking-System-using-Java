package com.banking.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }

    @Bean
    public Timer depositTimer(MeterRegistry registry) {
        return Timer.builder("banking.deposit.time")
                .description("Time taken to process deposits")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    @Bean
    public Timer withdrawTimer(MeterRegistry registry) {
        return Timer.builder("banking.withdraw.time")
                .description("Time taken to process withdrawals")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    @Bean
    public Timer transferTimer(MeterRegistry registry) {
        return Timer.builder("banking.transfer.time")
                .description("Time taken to process transfers")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }
}
