package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Страница с результатами")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDto<T> {

    @Schema(description = "Список элементов на странице")
    private List<T> content;

    @Schema(description = "Номер текущей страницы (начиная с 0)", example = "0")
    private int page;

    @Schema(description = "Размер страницы", example = "10")
    private int size;

    @Schema(description = "Общее количество элементов", example = "42")
    private long totalElements;

    @Schema(description = "Общее количество страниц", example = "5")
    private int totalPages;
}
