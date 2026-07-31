package com.cleanarchitecture.application.users.getbyid;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetUserByIdQueryHandlerTests {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserContext userContext = mock(UserContext.class);

    private final GetUserByIdQueryHandler handler = new GetUserByIdQueryHandler(
        userRepository, userContext);

    @Test
    void handle_shouldReturnUnauthorized_whenRequestingAnotherUsersData() {
        // Arrange
        when(userContext.getUserId()).thenReturn(UUID.randomUUID());
        var query = new GetUserByIdQuery(UUID.randomUUID());

        // Act
        Result<UserResponse> result = handler.handle(query);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.unauthorized());
    }

    @Test
    void handle_shouldReturnUser_whenRequestingOwnData() {
        // Arrange
        User user = new User("ana@test.com", "Ana", "Silva", "hashed");
        when(userContext.getUserId()).thenReturn(user.getId());
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        var query = new GetUserByIdQuery(user.getId());

        // Act
        Result<UserResponse> result = handler.handle(query);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isEqualTo(new UserResponse(
            user.getId(), "ana@test.com", "Ana", "Silva"));
    }
}
