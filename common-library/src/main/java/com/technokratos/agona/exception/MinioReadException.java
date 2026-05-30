package com.technokratos.agona.exception;

import org.springframework.http.HttpStatus;

public class MinioReadException extends ServiceException {
    public MinioReadException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
