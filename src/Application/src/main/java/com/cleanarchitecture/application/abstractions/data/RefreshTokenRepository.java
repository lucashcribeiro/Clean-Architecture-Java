package com.cleanarchitecture.application.abstractions.data;

import com.cleanarchitecture.domain.users.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {

    Optional<RefreshToken> findByToken(String token);

    void save(RefreshToken refreshToken);

    void delete(RefreshToken refreshToken);
}
