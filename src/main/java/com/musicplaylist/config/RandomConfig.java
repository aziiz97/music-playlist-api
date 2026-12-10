package com.musicplaylist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;
import java.util.random.RandomGenerator;

@Configuration
public class RandomConfig {

    /**
     * Shared by the shuffle strategies; injected so tests can use a seeded generator.
     * {@link Random} is thread-safe.
     */
    @Bean
    public RandomGenerator randomGenerator() {
        return new Random();
    }
}
