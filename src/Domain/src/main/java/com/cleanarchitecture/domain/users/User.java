package com.cleanarchitecture.domain.users;

import com.cleanarchitecture.sharedkernel.Entity;

import java.util.UUID;

public class User extends Entity {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String passwordHash;

    protected User() {
        // Persistence-only constructor (mapped externally in infrastructure/orm.xml).
    }

    public User(String email, String firstName, String lastName, String passwordHash) {
        this.id = UUID.randomUUID();
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
