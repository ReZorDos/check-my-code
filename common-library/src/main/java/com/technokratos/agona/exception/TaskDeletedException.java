package com.technokratos.agona.exception;

import java.util.UUID;

public class TaskDeletedException extends BadRequestException {
    public TaskDeletedException(UUID taskId) {
        super(String.format("Task with id = %s has been deleted and no longer accepts submissions or reviews", taskId));
    }
}
