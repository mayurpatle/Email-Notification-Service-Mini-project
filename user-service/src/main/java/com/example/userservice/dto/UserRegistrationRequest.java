package com.example.userservice.dto;

// -----------------------------------------------------------------------------
// This file is the INCOMING FORM the client fills out.
// We use a DTO (not the Entity) so the web layer is decoupled from the DB.
// Validation annotations make sure the form is correctly filled BEFORE any
// business logic runs.
// -----------------------------------------------------------------------------

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegistrationRequest {

    // Name must be present and between 2–100 characters.
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    // Email must be present AND match a valid email pattern.
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    private String email;
}
