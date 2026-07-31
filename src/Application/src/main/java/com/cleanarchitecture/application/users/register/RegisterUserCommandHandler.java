package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.application.abstractions.authentication.PasswordHasher;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.domain.users.UserRegisteredDomainEvent;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Transactional
final class RegisterUserCommandHandler implements CommandHandler<RegisterUserCommand, UUID> {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    RegisterUserCommandHandler(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Result<UUID> handle(RegisterUserCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            return Result.failure(UserErrors.EMAIL_NOT_UNIQUE);
        }

        User user = new User(
            command.email(),
            command.firstName(),
            command.lastName(),
            passwordHasher.hash(command.password()));

        user.raise(new UserRegisteredDomainEvent(user.getId()));

        userRepository.save(user);

        return Result.success(user.getId());
    }
}
