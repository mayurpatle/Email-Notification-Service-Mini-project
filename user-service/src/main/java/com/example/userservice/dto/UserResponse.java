package com.example.userservice.dto;

// -----------------------------------------------------------------------------
// This file is the OUTGOING RECEIPT we hand back to the client.
// We deliberately DON'T return the raw User entity — in real apps that might
// leak sensitive or internal fields. The DTO gives us full control over the
// API's public contract.
// -----------------------------------------------------------------------------

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Instant createdAt;
    private String message;   // friendly confirmation line
}
