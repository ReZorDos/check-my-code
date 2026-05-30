package com.technokratos.agona.events.model;

import java.util.UUID;

public record SubmissionInfo(
        UUID submissionId,
        UUID userId
) {
}
