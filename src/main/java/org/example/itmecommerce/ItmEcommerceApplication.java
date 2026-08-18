package org.example.itmecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
@ConfigurationPropertiesScan("org.example.itmecommerce.config")
public class ItmEcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ItmEcommerceApplication.class, args);
    }
}
