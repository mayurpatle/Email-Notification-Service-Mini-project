package com.example.notificationservice.service;

// -----------------------------------------------------------------------------
// This file is the EMAIL DEPARTMENT.
// In a real system, this class would call SendGrid, AWS SES, Mailgun, or an
// internal SMTP server. For demo purposes, we "send" the email by logging a
// formatted message to the console — which is exactly how you'd mock it in
// early development anyway.
// -----------------------------------------------------------------------------

import com.example.notificationservice.event.UserRegisteredEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    /**
     * Sends a welcome email to the newly registered user.
     *
     * Logic flow:
     *   1. Build the email body using the event data.
     *   2. "Send" it — here, print to console with clear formatting so it's
     *      obvious in the logs what happened.
     *   3. In production, swap the log.info block for a real SES/SMTP call.
     */
    public void sendWelcomeEmail(UserRegisteredEvent event) {
        String body = buildEmailBody(event);

        log.info("\n" +
                "=======================================================\n" +
                " SENDING WELCOME EMAIL\n" +
                "=======================================================\n" +
                " To      : {}\n" +
                " Subject : Welcome to our platform, {}!\n" +
                "-------------------------------------------------------\n" +
                "{}\n" +
                "=======================================================",
                event.getEmail(), event.getName(), body);
    }

    /**
     * Builds the plain-text body of the email.
     * Logic flow: a simple templated string; in a real app this would come
     * from a Thymeleaf/Freemarker template loaded from the classpath.
     */
    private String buildEmailBody(UserRegisteredEvent event) {
        return String.format(
                "Hi %s,%n%n" +
                "Thank you for signing up! Your account (ID: %d) was created " +
                "on %s.%n%n" +
                "We're thrilled to have you on board.%n%n" +
                "— The Team",
                event.getName(), event.getUserId(), event.getRegisteredAt());
    }
}
