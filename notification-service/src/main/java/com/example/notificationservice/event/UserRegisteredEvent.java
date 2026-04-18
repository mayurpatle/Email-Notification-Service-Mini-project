package com.example.notificationservice.event;

// -----------------------------------------------------------------------------
// This file is the CONSUMER-SIDE MIRROR of the event the producer sends.
// Important: in real microservices we'd put this in a shared 'events' library
// so both sides agree on the schema. For this demo we duplicate it to keep the
// two services fully independent — this is also the more realistic setup when
// the services are owned by different teams.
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
