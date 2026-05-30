package com.technokratos.agona.events.model;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record ReviewersAssignedEvent(
        UUID taskId,
        LocalDateTime reviewDeadline,
        List<ReviewAssignmentInfo> assignments
) {
}
