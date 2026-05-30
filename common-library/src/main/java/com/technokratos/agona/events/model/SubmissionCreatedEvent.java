package com.technokratos.agona.events.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record SubmissionCreatedEvent(
        UUID submissionId,
        UUID studentId,
        UUID taskId,
        int version,
        int fileCount,
        String status
) {
}
