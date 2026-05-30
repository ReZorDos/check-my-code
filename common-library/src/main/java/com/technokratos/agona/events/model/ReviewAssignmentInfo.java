package com.technokratos.agona.events.model;

import java.util.UUID;

public record ReviewAssignmentInfo(
        UUID taskId,
        UUID reviewerId,
        UUID submissionId,
        UUID authorId,
        String status
) {
}
