package com.technokratos.agona.currentuser;

import java.util.Set;

public record CurrentUserInfo(
        String id,
        String username,
        String email,
        Set<String> roles,
        boolean authenticated
) {
}
