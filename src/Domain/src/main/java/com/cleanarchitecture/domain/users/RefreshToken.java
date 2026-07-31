package com.cleanarchitecture.domain.users;

import java.time.Instant;
import java.util.UUID;

public class RefreshToken {

    private UUID id;
    private String token;
    private UUID userId;
    private Instant expiresOnUtc;
    private User user;

    protected RefreshToken() {
        // Persistence-only constructor (mapped externally in infrastructure/orm.xml).
    }

    public RefreshToken(String token, UUID userId, Instant expiresOnUtc) {
        this.id = UUID.randomUUID();
        this.token = token;
        this.userId = userId;
        this.expiresOnUtc = expiresOnUtc;
    }

    public UUID getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UUID getUserId() {
        return userId;
    }

    public Instant getExpiresOnUtc() {
        return expiresOnUtc;
    }

    public void setExpiresOnUtc(Instant expiresOnUtc) {
        this.expiresOnUtc = expiresOnUtc;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
