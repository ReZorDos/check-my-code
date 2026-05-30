package com.technokratos.agona.exception;

import org.springframework.http.HttpStatus;

public class ReviewDeadlineExpiredException extends ServiceException {
    public ReviewDeadlineExpiredException() {
        super("Review deadline has expired", HttpStatus.CONFLICT);
    }
}
