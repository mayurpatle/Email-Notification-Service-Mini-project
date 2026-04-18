package com.example.userservice.event;

// -----------------------------------------------------------------------------
// This file is the ENVELOPE we drop into the Kafka mailbox.
// It's a plain data carrier: no logic, no DB coupling. Any downstream consumer
// (email, SMS, analytics...) can read this envelope and decide what to do.
// -----------------------------------------------------------------------------

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserRegisteredEvent {

    private Long userId;
    private String name;
    private String email;
    private Instant registeredAt;
}
