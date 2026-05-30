package com.technokratos.agona.currentuser;

import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CurrentUserFacade {

    String currentId();

    default UUID currentIdAsUuid() {
        try {
            return UUID.fromString(currentId());
        } catch (IllegalArgumentException e) {
            throw new AccessDeniedException("User id is not a valid UUID: " + currentId());
        }
    }

    Optional<String> currentUsername();

    Optional<String> currentEmail();

    Set<String> currentRoles();

    boolean isAuthenticated();

    CurrentUserInfo currentUser();
}
