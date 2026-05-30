package com.technokratos.agona.exception;

public class ResubmissionNotAllowedException extends ConflictException {
    public ResubmissionNotAllowedException() {
        super("Resubmission is not allowed until all reviewers have completed their review");
    }
}
