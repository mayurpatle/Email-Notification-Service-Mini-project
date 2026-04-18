package com.example.userservice.controller;

// -----------------------------------------------------------------------------
// This file is the RECEPTIONIST at the front desk.
// Its only job is to receive HTTP requests, validate them, and hand them off
// to the UserService. It intentionally has NO business logic — that would
// violate Single Responsibility and make testing painful.
// -----------------------------------------------------------------------------

import com.example.userservice.dto.UserRegistrationRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Registers a new user.
     *
     * Logic flow:
     *   1. Spring deserializes JSON body into the DTO.
     *   2. @Valid kicks off bean-validation; invalid input returns 400.
     *   3. Delegate the real work to UserService.
     *   4. Wrap the response DTO in 201 Created + return.
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegistrationRequest request) {

        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Simple health-check endpoint.
     * Logic flow: returns a static 200 OK string — useful for liveness probes.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("user-service is UP");
    }
}
