package com.cleanarchitecture.application.users.getbyemail;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetUserByEmailQueryHandlerTests {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final GetUserByEmailQueryHandler handler =
        new GetUserByEmailQueryHandler(userRepository, userContext);

    @Test
    void handle_shouldReturnNotFound_whenEmailDoesNotExist() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        var result = handler.handle(new GetUserByEmailQuery("missing@test.com"));

        assertThat(result.getError()).isEqualTo(UserErrors.NOT_FOUND_BY_EMAIL);
    }

    @Test
    void handle_shouldReturnUnauthorized_whenUserRequestsAnotherAccount() {
        User user = user();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userContext.getUserId()).thenReturn(UUID.randomUUID());

        var result = handler.handle(new GetUserByEmailQuery(user.getEmail()));

        assertThat(result.getError()).isEqualTo(UserErrors.unauthorized());
    }

    @Test
    void handle_shouldReturnUser_whenUserRequestsOwnAccount() {
        User user = user();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userContext.getUserId()).thenReturn(user.getId());

        var result = handler.handle(new GetUserByEmailQuery(user.getEmail()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().id()).isEqualTo(user.getId());
        assertThat(result.getValue().email()).isEqualTo(user.getEmail());
    }

    private static User user() {
        return new User("user@test.com", "Test", "User", "hash");
    }
}
