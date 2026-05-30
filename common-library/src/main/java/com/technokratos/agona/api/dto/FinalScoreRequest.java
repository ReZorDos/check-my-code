package com.technokratos.agona.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
@Schema(description = "Запрос на выставление итоговой оценки")
public record FinalScoreRequest(

        @Schema(description = "UUID задачи", example = "fc0f1ab3-d87e-433a-99a9-52497ccb314a")
        UUID taskId,

        @Schema(description = "UUID студента", example = "0e9ddb52-e977-461d-92c6-34d4c202b96d")
        UUID studentId,

        @Schema(description = "Итоговая оценка (не может превышать максимальный балл задачи)", example = "85")
        int score

) {
}
