package com.example.userservice.repository;

// -----------------------------------------------------------------------------
// This file is the FILING CLERK.
// It knows how to put User folders into the cabinet (save) and pull them out
// (findBy...). Spring Data JPA writes all the SQL for us at runtime — we just
// declare the method signatures.
// -----------------------------------------------------------------------------

import com.example.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a user by email.
     * Logic flow: Spring Data parses the method name -> generates
     * `SELECT * FROM users WHERE email = ?` -> wraps the result in Optional.
     * We use this to prevent duplicate registrations.
     */
    Optional<User> findByEmail(String email);
}
