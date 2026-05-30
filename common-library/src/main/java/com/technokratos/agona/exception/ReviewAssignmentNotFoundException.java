package com.technokratos.agona.exception;

import java.util.UUID;

public class ReviewAssignmentNotFoundException extends NotFoundException {
    public ReviewAssignmentNotFoundException(UUID assignmentId) {
        super(String.format("Assignment with id = %s, not found", assignmentId));
    }
}
