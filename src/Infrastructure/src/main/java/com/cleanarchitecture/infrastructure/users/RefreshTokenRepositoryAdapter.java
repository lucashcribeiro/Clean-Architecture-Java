package com.cleanarchitecture.infrastructure.users;

import com.cleanarchitecture.application.abstractions.data.RefreshTokenRepository;
import com.cleanarchitecture.domain.users.RefreshToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpaRepository.findByToken(token);
    }

    @Override
    public void save(RefreshToken refreshToken) {
        jpaRepository.save(refreshToken);
    }

    @Override
    public void delete(RefreshToken refreshToken) {
        jpaRepository.delete(refreshToken);
    }
}
