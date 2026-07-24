package com.autodeals.infrastructure.config;

import com.autodeals.infrastructure.properties.AutodealsProperties;
import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {

    private final AutodealsProperties properties;

    public StripeConfig(AutodealsProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void configureStripe() {
        Stripe.apiKey = properties.getStripe().getApiKey();
    }
}
