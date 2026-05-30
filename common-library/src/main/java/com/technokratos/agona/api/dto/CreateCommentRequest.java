package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Запрос на создание комментария в ревью")
public record CreateCommentRequest(

        @Schema(description = "UUID назначения ревью", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
        UUID assignmentId,

        @Schema(description = "UUID сдачи, к которой относится комментарий", example = "b2c3d4e5-f6a7-8901-bcde-f01234567891")
        UUID submissionId,

        @Schema(description = "Путь к файлу внутри сдачи", example = "src/main/java/Solution.java")
        String filePath,

        @Schema(description = "Номер строки начала комментария", example = "10")
        int startLine,

        @Schema(description = "Номер строки конца комментария", example = "15")
        int endLine,

        @Schema(description = "Текст комментария", example = "Здесь лучше использовать Stream API")
        String content,

        @Schema(description = "UUID родительского комментария (для ответа на комментарий, необязательно)", nullable = true,
                example = "c3d4e5f6-a7b8-9012-cdef-012345678912")
        UUID parentCommentId

) {
}
