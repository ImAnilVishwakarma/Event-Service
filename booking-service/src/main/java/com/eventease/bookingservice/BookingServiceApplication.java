package com.eventease.bookingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.eventease.bookingservice",
        "com.eventease.controller",
        "com.eventease.serviceImpl",
        "com.eventease.dto",
        "com.eventease.entity",
        "com.eventease.repository",
        "com.eventease.exception",
        "com.eventease.config"
})
@EnableJpaRepositories(basePackages = "com.eventease.repository")
@EntityScan(basePackages = "com.eventease.entity")
public class BookingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}