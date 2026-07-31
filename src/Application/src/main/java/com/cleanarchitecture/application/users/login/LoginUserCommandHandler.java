package com.cleanarchitecture.application.users.login;

import com.cleanarchitecture.application.abstractions.authentication.PasswordHasher;
import com.cleanarchitecture.application.abstractions.authentication.TokenProvider;
import com.cleanarchitecture.application.abstractions.data.RefreshTokenRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import com.cleanarchitecture.domain.users.RefreshToken;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;

@Component
@Transactional
final class LoginUserCommandHandler implements CommandHandler<LoginUserCommand, AccessTokensResponse> {

    private static final int REFRESH_TOKEN_EXPIRATION_IN_DAYS = 7;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;
    private final DateTimeProvider dateTimeProvider;

    LoginUserCommandHandler(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider,
            DateTimeProvider dateTimeProvider) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
        this.dateTimeProvider = dateTimeProvider;
    }

    @Override
    public Result<AccessTokensResponse> handle(LoginUserCommand command) {
        Optional<User> found = userRepository.findByEmail(command.email());

        if (found.isEmpty()) {
            return Result.failure(UserErrors.NOT_FOUND_BY_EMAIL);
        }

        User user = found.get();

        if (!passwordHasher.verify(command.password(), user.getPasswordHash())) {
            return Result.failure(UserErrors.NOT_FOUND_BY_EMAIL);
        }

        String accessToken = tokenProvider.create(user);

        RefreshToken refreshToken = new RefreshToken(
            tokenProvider.generateRefreshToken(),
            user.getId(),
            dateTimeProvider.now().plus(Duration.ofDays(REFRESH_TOKEN_EXPIRATION_IN_DAYS)));

        refreshTokenRepository.save(refreshToken);

        return Result.success(new AccessTokensResponse(accessToken, refreshToken.getToken()));
    }
}
