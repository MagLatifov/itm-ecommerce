package org.example.itmecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableRetry
public class ItmEcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ItmEcommerceApplication.class, args);
    }
}
