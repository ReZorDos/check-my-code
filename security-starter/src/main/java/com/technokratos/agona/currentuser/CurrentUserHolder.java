package com.technokratos.agona.currentuser;

import lombok.Setter;

public final class CurrentUserHolder {

    @Setter
    private static volatile CurrentUserFacade facade;

    private CurrentUserHolder() {
    }

    static CurrentUserFacade getFacade() {
        if (facade == null) {
            throw new IllegalStateException("CurrentUserFacade is not initialized");
        }
        return facade;
    }
}
