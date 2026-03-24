package com.manjeplus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration generale de l'application.
 * Declare les beans partages (RestTemplate, etc).
 */
@Configuration
public class AppConfig {

    /** RestTemplate pour les appels HTTP vers MonCash */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}