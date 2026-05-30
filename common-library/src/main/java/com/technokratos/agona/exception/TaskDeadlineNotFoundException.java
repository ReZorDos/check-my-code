package com.technokratos.agona.exception;

import java.util.UUID;

public class TaskDeadlineNotFoundException extends NotFoundException {
    public TaskDeadlineNotFoundException(UUID taskId) {
        super(String.format("Task deadline not found for taskId: %s", taskId));
    }
}
