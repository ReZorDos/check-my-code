package com.technokratos.agona.exception;

import java.time.LocalDateTime;

public class DeadlineIsExpiredException extends ConflictException {
    public DeadlineIsExpiredException(LocalDateTime time) {
        super(String.format("The deadline = %s for this task has passed", time));
    }
}
