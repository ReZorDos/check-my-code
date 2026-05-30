package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Запрос на обновление текста комментария")
public record UpdateCommentRequest(

        @Schema(description = "Новый текст комментария", example = "Исправленный комментарий: используй Stream API")
        String content

) {
}
