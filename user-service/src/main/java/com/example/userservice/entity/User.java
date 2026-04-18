package com.example.userservice.entity;

// -----------------------------------------------------------------------------
// This file is the BLUEPRINT of a row in the `users` table.
// Think of it as the shape of a filing-cabinet folder: every new user gets a
// folder with exactly these fields stamped on it.
// -----------------------------------------------------------------------------

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    // Primary key. `IDENTITY` means the database auto-increments it for us.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The user's display name — required, max 100 chars.
    @Column(nullable = false, length = 100)
    private String name;

    // Unique email — we don't allow two users with the same email.
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Timestamp of when this record was created. Set once, never updated.
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * JPA callback: runs automatically just before the row is INSERTed.
     * Logic flow: we don't trust the client to send a timestamp, so we stamp
     * it server-side at the last possible moment.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
