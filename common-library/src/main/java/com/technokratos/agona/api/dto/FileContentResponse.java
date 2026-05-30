package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
@Schema(description = "Ответ с содержимым файла")
public record FileContentResponse(
        @Schema(description = "Имя файла", example = "Main.java")
        String fileName,

        @Schema(description = "Путь к файлу внутри архива", example = "src/main/java/Main.java")
        String filePath,

        @Schema(description = "Строки файла (индекс 0 = строка 1)")
        List<String> lines,

        @Schema(description = "Размер файла в байтах", example = "1024")
        Long fileSize,

        @Schema(description = "Общее число строк", example = "67")
        Integer totalLines
) {
}
