package com.technokratos.agona.currentuser;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static String currentId() {
        return CurrentUserHolder.getFacade().currentId();
    }

    public static UUID currentIdAsUuid() {
        return CurrentUserHolder.getFacade().currentIdAsUuid();
    }

    public static Optional<String> currentUsername() {
        return CurrentUserHolder.getFacade().currentUsername();
    }

    public static Optional<String> currentEmail() {
        return CurrentUserHolder.getFacade().currentEmail();
    }

    public static Set<String> currentRoles() {
        return CurrentUserHolder.getFacade().currentRoles();
    }

    public static boolean isAuthenticated() {
        return CurrentUserHolder.getFacade().isAuthenticated();
    }

    public static CurrentUserInfo get() {
        return CurrentUserHolder.getFacade().currentUser();
    }
}
