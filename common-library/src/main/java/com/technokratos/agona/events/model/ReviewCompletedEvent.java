package com.technokratos.agona.events.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ReviewCompletedEvent(
        UUID authorId,
        String type,
        UUID assignmentId,
        UUID submissionId,
        int round
) {
}
