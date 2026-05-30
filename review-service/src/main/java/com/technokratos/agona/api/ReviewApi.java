package com.technokratos.agona.api;

import com.technokratos.agona.api.dto.CreateCommentRequest;
import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.api.dto.UpdateCommentRequest;
import com.technokratos.agona.api.dto.UserReviewingSubmissionResponseDto;
import com.technokratos.agona.enums.AssignmentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/review")
@Tag(name = "Review | Ревью", description = "Управление ревью и комментариями к сдачам")
public interface ReviewApi {

    @Operation(
            summary = "Получить все комментарии по ревью",
            description = "Возвращает дерево комментариев для заданного назначения ревью. " +
                    "Доступно автору сдачи или ревьюверу"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список комментариев успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewResponseDto.class)))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа к данному ревью"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью не найдено")
    })
    @GetMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<ReviewResponseDto> getReview(
            @Parameter(description = "UUID назначения ревью", required = true)
            @PathVariable("assignmentId") UUID assignmentId
    );

    @Operation(
            summary = "Добавить комментарий",
            description = "Создаёт новый комментарий (или ответ на существующий) в рамках назначения ревью"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Комментарий успешно создан",
                    content = @Content(schema = @Schema(implementation = ReviewResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры комментария (строки, файл)"),
            @ApiResponse(responseCode = "403", description = "Нет доступа к данному ревью"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью или родительский комментарий не найден")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT')")
    ReviewResponseDto createComment(@RequestBody CreateCommentRequest createCommentRequest);

    @Operation(
            summary = "Завершить ревью",
            description = "Помечает назначение ревью как завершённое. Доступно только ревьюверу"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ревью успешно завершено"),
            @ApiResponse(responseCode = "403", description = "Нет доступа: не является ревьювером"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью не найдено")
    })
    @PatchMapping("/{assignmentId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    void completeReview(
            @Parameter(description = "UUID назначения ревью", required = true)
            @PathVariable("assignmentId") UUID assignmentId
    );

    @Operation(
            summary = "Получить сдачи, которые нужно проверить",
            description = "Возвращает список сдач, назначенных текущему пользователю для ревью. " +
                    "Можно фильтровать по статусу"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserReviewingSubmissionResponseDto.class)))
            )
    })
    @GetMapping("/my-reviews")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<UserReviewingSubmissionResponseDto> getSubmissionsToReview(
            @Parameter(description = "Фильтр по статусу назначения (необязательно)")
            @RequestParam(required = false) AssignmentStatus status
    );

    @Operation(
            summary = "Получить ревью моих сдач",
            description = "Возвращает все назначения ревью, где текущий пользователь является автором сдачи"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewAssignmentDto.class)))
            )
    })
    @GetMapping("/my-submission-reviews")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<ReviewAssignmentDto> getMySubmissionReviews();

    @Operation(
            summary = "Обновить комментарий",
            description = "Изменяет содержимое существующего комментария. Доступно только его автору"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Комментарий успешно обновлён",
                    content = @Content(schema = @Schema(implementation = ReviewResponseDto.class))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа: не является автором комментария"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью или комментарий не найден")
    })
    @PatchMapping("/{assignmentId}/comments/{commentId}")
    @PreAuthorize("hasRole('STUDENT')")
    ReviewResponseDto updateComment(
            @Parameter(description = "UUID назначения ревью", required = true)
            @PathVariable("assignmentId") UUID assignmentId,
            @Parameter(description = "UUID комментария", required = true)
            @PathVariable("commentId") UUID commentId,
            @RequestBody UpdateCommentRequest request
    );

    @Operation(
            summary = "Получить корневые комментарии",
            description = "Возвращает список комментариев верхнего уровня без вложенных ответов"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список комментариев получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewResponseDto.class)))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа к данному ревью"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью не найдено")
    })
    @GetMapping("/{assignmentId}/comments")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<ReviewResponseDto> getRootComments(
            @Parameter(description = "UUID назначения ревью", required = true)
            @PathVariable("assignmentId") UUID assignmentId
    );

    @Operation(
            summary = "Получить комментарий с ответами",
            description = "Возвращает конкретный комментарий вместе со всеми вложенными ответами"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Комментарий с ответами получен",
                    content = @Content(schema = @Schema(implementation = ReviewResponseDto.class))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа или комментарий не принадлежит этому ревью"),
            @ApiResponse(responseCode = "404", description = "Назначение ревью или комментарий не найден")
    })
    @GetMapping("/{assignmentId}/comments/{commentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    ReviewResponseDto getCommentWithReplies(
            @Parameter(description = "UUID назначения ревью", required = true)
            @PathVariable("assignmentId") UUID assignmentId,
            @Parameter(description = "UUID комментария", required = true)
            @PathVariable("commentId") UUID commentId
    );

    @Operation(
            summary = "Получить назначения последнего раунда",
            description = "Возвращает все назначения ревью для последнего (максимального) раунда " +
                    "по заданной задаче и автору сдачи. Доступно автору или ревьюверам этого раунда"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список назначений успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewAssignmentDto.class)))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа: не является автором или ревьювером этого раунда")
    })
    @GetMapping("/task/{taskId}/author/{authorId}/round/latest")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<ReviewAssignmentDto> getLatestRoundAssignments(
            @Parameter(description = "UUID задачи", required = true)
            @PathVariable("taskId") UUID taskId,
            @Parameter(description = "UUID автора сдачи", required = true)
            @PathVariable("authorId") UUID authorId
    );

    @Operation(
            summary = "Получить назначения конкретного раунда",
            description = "Возвращает все назначения ревью для указанного раунда " +
                    "по заданной задаче и автору сдачи. Доступно автору или ревьюверам этого раунда"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список назначений успешно получен",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewAssignmentDto.class)))
            ),
            @ApiResponse(responseCode = "403", description = "Нет доступа: не является автором или ревьювером этого раунда"),
            @ApiResponse(responseCode = "404", description = "Назначений для указанного раунда не найдено")
    })
    @GetMapping("/task/{taskId}/author/{authorId}/round/{round}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<ReviewAssignmentDto> getAssignmentsByRound(
            @Parameter(description = "UUID задачи", required = true)
            @PathVariable("taskId") UUID taskId,
            @Parameter(description = "UUID автора сдачи", required = true)
            @PathVariable("authorId") UUID authorId,
            @Parameter(description = "Номер раунда ревью", required = true)
            @PathVariable("round") int round
    );

}
