package com.cleanarchitecture.application.users.getbyemail;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
final class GetUserByEmailQueryHandler implements QueryHandler<GetUserByEmailQuery, UserResponse> {

    private final UserRepository userRepository;
    private final UserContext userContext;

    GetUserByEmailQueryHandler(UserRepository userRepository, UserContext userContext) {
        this.userRepository = userRepository;
        this.userContext = userContext;
    }

    @Override
    public Result<UserResponse> handle(GetUserByEmailQuery query) {
        return userRepository.findByEmail(query.email())
            .map(user -> {
                if (!user.getId().equals(userContext.getUserId())) {
                    return Result.<UserResponse>failure(UserErrors.unauthorized());
                }

                return Result.success(new UserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName()));
            })
            .orElseGet(() -> Result.failure(UserErrors.NOT_FOUND_BY_EMAIL));
    }
}
