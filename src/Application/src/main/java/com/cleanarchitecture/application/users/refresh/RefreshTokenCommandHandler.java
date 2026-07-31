package com.cleanarchitecture.application.users.refresh;

import com.cleanarchitecture.application.abstractions.authentication.TokenProvider;
import com.cleanarchitecture.application.abstractions.data.RefreshTokenRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import com.cleanarchitecture.domain.users.RefreshToken;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Component
@Transactional
final class RefreshTokenCommandHandler implements CommandHandler<RefreshTokenCommand, AccessTokensResponse> {

    private static final int REFRESH_TOKEN_EXPIRATION_IN_DAYS = 7;

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenProvider tokenProvider;
    private final DateTimeProvider dateTimeProvider;

    RefreshTokenCommandHandler(
            RefreshTokenRepository refreshTokenRepository,
            TokenProvider tokenProvider,
            DateTimeProvider dateTimeProvider) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenProvider = tokenProvider;
        this.dateTimeProvider = dateTimeProvider;
    }

    @Override
    public Result<AccessTokensResponse> handle(RefreshTokenCommand command) {
        Optional<RefreshToken> found = refreshTokenRepository.findByToken(command.refreshToken());
        Instant now = dateTimeProvider.now();

        if (found.isEmpty() || found.get().getExpiresOnUtc().isBefore(now)) {
            return Result.failure(UserErrors.INVALID_REFRESH_TOKEN);
        }

        RefreshToken refreshToken = found.get();

        String accessToken = tokenProvider.create(refreshToken.getUser());
        String newRefreshToken = tokenProvider.generateRefreshToken();

        // Token rotation: the used refresh token is replaced by a fresh one.
        refreshToken.setToken(newRefreshToken);
        refreshToken.setExpiresOnUtc(now.plus(Duration.ofDays(REFRESH_TOKEN_EXPIRATION_IN_DAYS)));

        refreshTokenRepository.save(refreshToken);

        return Result.success(new AccessTokensResponse(accessToken, newRefreshToken));
    }
}
