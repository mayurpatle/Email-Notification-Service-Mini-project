package com.example.notificationservice.kafka;

// -----------------------------------------------------------------------------
// This file is the EVER-VIGILANT POSTAL WORKER at the Kafka mailbox.
// It sits on a thread, constantly polling the topic. The moment a message
// arrives, the @KafkaListener annotation tells Spring to hand it straight to
// the listen() method. From there, we delegate to the EmailService.
// -----------------------------------------------------------------------------

import com.example.notificationservice.event.UserRegisteredEvent;
import com.example.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegistrationListener {

    private final EmailService emailService;

    /**
     * Consumes one UserRegisteredEvent from the topic.
     *
     * Logic flow:
     *   1. Spring Kafka deserializes the incoming JSON bytes into a
     *      UserRegisteredEvent object using the ConsumerFactory we configured.
     *   2. It also pulls metadata (partition, offset) from Kafka headers for
     *      observability.
     *   3. We log receipt, then hand the event to EmailService.
     *   4. If this method returns normally, Spring commits the offset so the
     *      message isn't re-delivered. If it throws, Spring's default error
     *      handler logs and skips (configurable for retry/DLQ in production).
     */
    @KafkaListener(
            topics = "${app.kafka.topic.user-registered}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(
            @Payload UserRegisteredEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received event from partition={}, offset={}: {}",
                partition, offset, event);

        emailService.sendWelcomeEmail(event);

        log.info("Successfully processed registration for userId={}",
                event.getUserId());
    }
}
