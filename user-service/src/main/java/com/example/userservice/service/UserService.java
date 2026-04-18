package com.example.userservice.service;

// -----------------------------------------------------------------------------
// This file is the MANAGER of the registration process.
// The Controller just routes; the Service actually *orchestrates* the work:
// validate business rules -> save to DB -> announce the event -> return receipt.
// Keeping this logic here (not in the Controller) is the Single Responsibility
// Principle in practice.
// -----------------------------------------------------------------------------

import com.example.userservice.dto.UserRegistrationRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.entity.User;
import com.example.userservice.event.UserRegisteredEvent;
import com.example.userservice.kafka.UserEventPublisher;
import com.example.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserEventPublisher eventPublisher;

    /**
     * Registers a new user end-to-end.
     *
     * Logic flow:
     *   1. Guard clause: reject if email already exists (business rule).
     *   2. Build the User entity from the request DTO.
     *   3. Save via the repository -> DB assigns an ID.
     *   4. Build a UserRegisteredEvent from the saved entity.
     *   5. Hand the event to the publisher (fire-and-forget style).
     *   6. Return a UserResponse DTO to the controller.
     *
     * @Transactional ensures the DB insert is committed BEFORE we publish.
     * If the publish fails, the user is still safely saved — we never lose data.
     * (Advanced: for at-least-once delivery, use the outbox pattern.)
     */
    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        // 1. Business-rule check
        userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            throw new IllegalStateException(
                    "A user with email '" + request.getEmail() + "' already exists.");
        });

        // 2-3. Persist
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .build();
        User saved = userRepository.save(user);
        log.info("Saved user id={}, email={}", saved.getId(), saved.getEmail());

        // 4-5. Announce
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .registeredAt(saved.getCreatedAt())
                .build();
        eventPublisher.publish(event);

        // 6. Receipt
        return UserResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .email(saved.getEmail())
                .createdAt(saved.getCreatedAt())
                .message("User registered successfully. Welcome email is on its way!")
                .build();
    }
}
