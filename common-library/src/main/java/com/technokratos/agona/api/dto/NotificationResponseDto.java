package com.technokratos.agona.api.dto;

import com.technokratos.agona.enums.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Уведомление пользователя")
public record NotificationResponseDto(

        @Schema(description = "Идентификатор уведомления", example = "507f1f77bcf86cd799439011")
        String id,

        @Schema(description = "Тип уведомления")
        NotificationType type,

        @Schema(description = "Текст уведомления", example = "Ваша сдача была проверена")
        String message,

        @Schema(description = "Признак прочитанности уведомления", example = "false")
        boolean read,

        @Schema(description = "Дата и время создания уведомления", example = "2025-01-10T12:00:00")
        LocalDateTime createdAt

) {
}
