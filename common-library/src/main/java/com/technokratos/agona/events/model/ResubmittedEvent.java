package com.technokratos.agona.events.model;

import java.util.UUID;

public record ResubmittedEvent(
        UUID taskId,
        UUID authorId,
        UUID newSubmissionId
) {
}
