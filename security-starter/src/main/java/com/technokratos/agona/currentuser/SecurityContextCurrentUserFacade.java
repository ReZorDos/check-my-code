package com.technokratos.agona.currentuser;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class SecurityContextCurrentUserFacade implements CurrentUserFacade {

    private final String idClaim;
    private final String usernameClaim;
    private final String emailClaim;

    public SecurityContextCurrentUserFacade(String idClaim, String usernameClaim, String emailClaim) {
        this.idClaim = idClaim;
        this.usernameClaim = usernameClaim;
        this.emailClaim = emailClaim;
    }

    @Override
    public String currentId() {
        String id = jwt().getClaimAsString(idClaim);
        if (id == null || id.isBlank()) {
            throw new AccessDeniedException("Current user id claim is missing: " + idClaim);
        }
        return id;
    }

    @Override
    public Optional<String> currentUsername() {
        return Optional.ofNullable(jwt().getClaimAsString(usernameClaim));
    }

    @Override
    public Optional<String> currentEmail() {
        return Optional.ofNullable(jwt().getClaimAsString(emailClaim));
    }

    @Override
    public Set<String> currentRoles() {
        Authentication authentication = authentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    @Override
    public CurrentUserInfo currentUser() {
        return new CurrentUserInfo(
                currentId(),
                currentUsername().orElse(null),
                currentEmail().orElse(null),
                currentRoles(),
                isAuthenticated()
        );
    }

    private Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthenticatedUserException("Current user is not authenticated");
        }
        return authentication;
    }

    private Jwt jwt() {
        Authentication authentication = authentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            return jwtAuthenticationToken.getToken();
        }
        throw new AccessDeniedException("JWT authentication is not available");
    }
}
