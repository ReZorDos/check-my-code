package com.technokratos.agona.exception;

import java.util.UUID;

public class SubmissionNotFoundException extends NotFoundException {
    public SubmissionNotFoundException(UUID id) {
        super(String.format("Submission with id = %s not found", id));
    }
    public SubmissionNotFoundException(UUID id, UUID taskId) {
        super(String.format("Submission with taskId = %s and userId = %s not found", id, taskId));
    }
}
