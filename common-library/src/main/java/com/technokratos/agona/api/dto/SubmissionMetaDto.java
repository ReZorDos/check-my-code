package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Метаданные сдачи (только идентификатор задачи)")
public record SubmissionMetaDto(

        @Schema(description = "UUID задачи", example = "fc0f1ab3-d87e-433a-99a9-52497ccb314a")
        UUID taskId

) {
}
