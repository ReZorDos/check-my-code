package com.technokratos.agona.events.model;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record TaskCreatedEvent(
        UUID taskId,
        LocalDateTime deadline,
        LocalDateTime reviewDeadline,
        Integer maxScore,
        boolean deleted
) {
}
