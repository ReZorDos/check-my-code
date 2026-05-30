package com.technokratos.agona.events.model;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record ReviewersAllocatedEvent(
        UUID taskId,
        LocalDateTime deadline,
        LocalDateTime reviewDeadline,
        List<SubmissionInfo> submissions
) {
}
