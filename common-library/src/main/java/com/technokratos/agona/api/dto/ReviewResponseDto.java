package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Комментарий ревью с вложенными ответами")
public record ReviewResponseDto(

        @Schema(description = "UUID комментария", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
        UUID id,

        @Schema(description = "UUID назначения ревью", example = "b2c3d4e5-f6a7-8901-bcde-f01234567891")
        UUID assignmentId,

        @Schema(description = "Путь к файлу, к которому относится комментарий", example = "src/main/java/Solution.java")
        String filePath,

        @Schema(description = "Номер строки начала комментария", example = "10")
        int startLine,

        @Schema(description = "Номер строки конца комментария", example = "15")
        int endLine,

        @Schema(description = "Текст комментария", example = "Здесь лучше использовать Stream API")
        String content,

        @Schema(description = "Номер раунда ревью", example = "1")
        int round,

        @Schema(description = "Дата и время создания комментария", example = "2025-01-10T12:00:00")
        LocalDateTime createdAt,

        @Schema(description = "Вложенные ответы на комментарий")
        List<ReviewResponseDto> replies

) {
}
