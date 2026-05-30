package com.technokratos.agona.events.model;

import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record ReviewersCreatedEvent(
        UUID taskId,
        LocalDateTime reviewDeadline,
        List<ReviewAssignmentDto> reviews
) {
}
