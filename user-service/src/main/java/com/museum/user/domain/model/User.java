package com.museum.user.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class User {

    private final UUID id;
    private String username;
    private String email;
    private String passwordHash;
    private Instant passwordChangedAt;
    private UserRole role;
    private String firstName;
    private String lastName;
    private String phone;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;

    public User(UUID id, String username, String email, String passwordHash,
                Instant passwordChangedAt, UserRole role, String firstName,
                String lastName, String phone, boolean active,
                Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.username = Objects.requireNonNull(username, "username");
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.passwordChangedAt = passwordChangedAt;
        this.role = Objects.requireNonNull(role, "role");
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName = Objects.requireNonNull(lastName, "lastName");
        this.phone = phone;
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static User register(String username, String email, String passwordHash,
                                UserRole role, String firstName, String lastName,
                                String phone) {
        Instant now = Instant.now();
        return new User(UUID.randomUUID(), username, email, passwordHash, now,
                role, firstName, lastName, phone, true, now, now);
    }

    /** Returns true if any credential-bearing field actually changed. */
    public boolean updateProfile(String email, String firstName, String lastName,
                                 String phone, UserRole role, Boolean active) {
        boolean changed = false;
        if (email != null && !email.equals(this.email)) {
            this.email = email; changed = true;
        }
        if (firstName != null && !firstName.equals(this.firstName)) {
            this.firstName = firstName; changed = true;
        }
        if (lastName != null && !lastName.equals(this.lastName)) {
            this.lastName = lastName; changed = true;
        }
        if (phone != null && !phone.equals(this.phone)) {
            this.phone = phone; changed = true;
        }
        if (role != null && role != this.role) {
            this.role = role; changed = true;
        }
        if (active != null && active != this.active) {
            this.active = active; changed = true;
        }
        if (changed) this.updatedAt = Instant.now();
        return changed;
    }

    /** Returns true if username or password actually changed (Observer trigger). */
    public boolean changeCredentials(String newUsername, String newPasswordHash) {
        boolean changed = false;
        if (newUsername != null && !newUsername.equals(this.username)) {
            this.username = newUsername;
            changed = true;
        }
        if (newPasswordHash != null && !newPasswordHash.equals(this.passwordHash)) {
            this.passwordHash = newPasswordHash;
            this.passwordChangedAt = Instant.now();
            changed = true;
        }
        if (changed) this.updatedAt = Instant.now();
        return changed;
    }

    public Credentials credentials() {
        return new Credentials(username, passwordHash, passwordChangedAt);
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Instant getPasswordChangedAt() { return passwordChangedAt; }
    public UserRole getRole() { return role; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
