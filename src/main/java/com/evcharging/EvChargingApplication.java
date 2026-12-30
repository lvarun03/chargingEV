package com.evcharging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the EV Charging Station Management System.
 * Full-stack Spring Boot 3 + Thymeleaf + Spring Data JPA + MySQL 8 application.
 */
@SpringBootApplication
@EnableScheduling
public class EvChargingApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvChargingApplication.class, args);
    }
}
