package com.cleanarchitecture.infrastructure.authentication;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class AuthenticatedUserContext implements UserContext {

    @Override
    public UUID getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new UserContextUnavailableException();
        }

        return userId;
    }
}
