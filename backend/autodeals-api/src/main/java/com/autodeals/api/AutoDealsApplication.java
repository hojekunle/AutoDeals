package com.autodeals.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.autodeals")
@EntityScan(basePackages = "com.autodeals.domain.entity")
@EnableJpaRepositories(basePackages = "com.autodeals.infrastructure.persistence")
public class AutoDealsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoDealsApplication.class, args);
    }
}
