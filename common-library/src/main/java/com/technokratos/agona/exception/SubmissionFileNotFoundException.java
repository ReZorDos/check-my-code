package com.technokratos.agona.exception;

import java.util.UUID;

public class SubmissionFileNotFoundException extends NotFoundException {
    public SubmissionFileNotFoundException(String filePath, UUID submissionId) {
        super(String.format("File = '%s' not found in submission = %s", filePath, submissionId));
    }
}
