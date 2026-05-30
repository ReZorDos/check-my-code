package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Назначение ревью")
public record ReviewAssignmentDto(

        @Schema(description = "UUID назначения ревью", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
        UUID id,

        @Schema(description = "UUID задачи", example = "fc0f1ab3-d87e-433a-99a9-52497ccb314a")
        UUID taskId,

        @Schema(description = "UUID ревьювера", example = "11111111-2222-3333-4444-555555555555")
        UUID reviewerId,

        @Schema(description = "UUID сдачи", example = "b2c3d4e5-f6a7-8901-bcde-f01234567891")
        UUID submissionId,

        @Schema(description = "UUID автора сдачи", example = "0e9ddb52-e977-461d-92c6-34d4c202b96d")
        UUID authorId,

        @Schema(description = "Статус назначения", example = "IN_PROGRESS")
        String status,

        @Schema(description = "Номер раунда ревью", example = "1")
        int round

) {
}
