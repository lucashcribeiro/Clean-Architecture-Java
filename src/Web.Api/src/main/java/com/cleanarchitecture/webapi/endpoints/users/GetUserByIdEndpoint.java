package com.cleanarchitecture.webapi.endpoints.users;

import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.application.users.getbyid.GetUserByIdQuery;
import com.cleanarchitecture.application.users.getbyid.UserResponse;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.USERS)
class GetUserByIdEndpoint {

    private final QueryHandler<GetUserByIdQuery, UserResponse> handler;

    GetUserByIdEndpoint(QueryHandler<GetUserByIdQuery, UserResponse> handler) {
        this.handler = handler;
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('" + Permissions.USERS_ACCESS + "')")
    ResponseEntity<?> handle(@PathVariable UUID userId) {
        var query = new GetUserByIdQuery(userId);

        Result<UserResponse> result = handler.handle(query);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
