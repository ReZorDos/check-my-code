package com.technokratos.agona.exception;

import org.springframework.http.HttpStatus;

public class ValidationException extends ServiceException {
    public ValidationException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
