package com.cleanarchitecture.application.users.getbyid;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
final class GetUserByIdQueryHandler implements QueryHandler<GetUserByIdQuery, UserResponse> {

    private final UserRepository userRepository;
    private final UserContext userContext;

    GetUserByIdQueryHandler(UserRepository userRepository, UserContext userContext) {
        this.userRepository = userRepository;
        this.userContext = userContext;
    }

    @Override
    public Result<UserResponse> handle(GetUserByIdQuery query) {
        if (!userContext.getUserId().equals(query.userId())) {
            return Result.failure(UserErrors.unauthorized());
        }

        return userRepository.findById(query.userId())
            .map(user -> Result.success(new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName())))
            .orElseGet(() -> Result.failure(UserErrors.notFound(query.userId())));
    }
}
