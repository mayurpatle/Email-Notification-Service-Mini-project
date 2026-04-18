package com.example.userservice.kafka;

// -----------------------------------------------------------------------------
// This file is the DISPATCHER standing by the Kafka mailbox.
// Its one job: take a UserRegisteredEvent and drop it onto the topic. Nothing
// else in the app knows (or cares) that Kafka is even being used — they just
// call publish().
// -----------------------------------------------------------------------------

import com.example.userservice.event.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    // Injected via constructor (Lombok's @RequiredArgsConstructor).
    // Using `final` fields + constructor injection = immutable + testable.
    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    @Value("${app.kafka.topic.user-registered}")
    private String topicName;

    /**
     * Publishes a UserRegisteredEvent to the configured topic.
     *
     * Logic flow:
     *   1. Use the user's email as the Kafka message KEY -> guarantees all
     *      events for the same user land on the same partition (ordering).
     *   2. kafkaTemplate.send() returns a CompletableFuture — we attach a
     *      callback so we can log success/failure without blocking the caller.
     *   3. The UserService method returns immediately; the network send
     *      happens asynchronously on Spring-Kafka's producer thread.
     */
    public void publish(UserRegisteredEvent event) {
        log.info("Publishing event to Kafka topic '{}': {}", topicName, event);

        CompletableFuture<SendResult<String, UserRegisteredEvent>> future =
                kafkaTemplate.send(topicName, event.getEmail(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published successfully. offset={}, partition={}",
                        result.getRecordMetadata().offset(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to publish event {}: {}", event, ex.getMessage(), ex);
            }
        });
    }
}
