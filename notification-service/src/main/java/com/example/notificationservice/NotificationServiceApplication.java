package com.example.notificationservice;

// -----------------------------------------------------------------------------
// This file is the IGNITION KEY of the Notification Service.
// It runs independently on port 8082. Its sole purpose is to listen for Kafka
// events and react to them. It knows NOTHING about the User Service — they
// only share a topic name and an event schema.
// -----------------------------------------------------------------------------

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NotificationServiceApplication {

    /**
     * Entry point.
     * Logic flow: JVM -> SpringApplication.run() -> Spring context comes up,
     * the @KafkaListener on UserRegistrationListener starts polling the topic.
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
