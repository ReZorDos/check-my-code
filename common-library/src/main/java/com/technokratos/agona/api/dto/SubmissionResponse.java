package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Ответ со сдачей домашнего задания")
public record SubmissionResponse(
        @Schema(description = "UUID сдачи", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID submissionId,

        @Schema(description = "UUID студента", example = "0e9ddb52-e977-461d-92c6-34d4c202b96d")
        UUID studentId,

        @Schema(description = "UUID задачи", example = "fc0f1ab3-d87e-433a-99a9-52497ccb314a")
        UUID taskId,

        @Schema(description = "Количество загруженных файлов", example = "5")
        int fileCount,

        @Schema(description = "Итоговая оценка преподавателя", example = "85")
        Integer finalScore,

        @Schema(description = "Список файлов с содержимым")
        List<FileContentResponse> files
) {
}
