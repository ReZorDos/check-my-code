package com.technokratos.agona.exception;

import java.util.UUID;

public class SubmissionByStudentIdNotFoundException extends NotFoundException {
    public SubmissionByStudentIdNotFoundException(UUID studentId) {
        super(String.format("Submission with studentId = %s, not found", studentId));
    }
}
