package com.technokratos.agona.api;

import com.technokratos.agona.api.dto.FinalScoreRequest;
import com.technokratos.agona.api.dto.SubmissionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RequestMapping("api/v1/submission")
@Tag(name = "Submission | Сдача работы", description = "Сабмишн")
public interface SubmissionApi {

    @Operation(
            summary = "Сдать домашнее задание",
            description = "Загрузка нескольких файлов в качестве ответа на домашнее задание"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешная сдача задания",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Дедлайн сдачи истек"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Задача не найдена"
            )
    })
    @PostMapping("/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('STUDENT')")
    SubmissionResponse submit(@PathVariable("taskId") UUID taskId,
                              @RequestParam("files") List<MultipartFile> files);


    @Operation(
            summary = "Получить файлы сдачи",
            description = "Получение всех файлов, загруженных студентом для конкретного задания"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Файлы успешно получены",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Сдача не найдена"
            )
    })
    @GetMapping("/file/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    SubmissionResponse getAllFilesTask(@PathVariable("taskId") UUID taskId);


    @Operation(
            summary = "Получить все сдачи по задаче",
            description = "Получение списка всех сдач для конкретного задания"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список сдач успешно получен"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Задача не найдена"
            )
    })
    @GetMapping("/task/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('TEACHER')")
    List<SubmissionResponse> getAllSubmissionsOfTask(@PathVariable("taskId") UUID taskId);


    @Operation(
            summary = "Сдать домашнее задание ZIP архивом",
            description = "Загрузка ZIP архива с автоматической распаковкой и сохранением структуры папок"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ZIP архив успешно загружен и распакован",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверный запрос (дедлайн истек, не ZIP файл или неверные параметры)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Задача не найдена"
            )
    })
    @PostMapping("/zip/{taskId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('STUDENT')")
    SubmissionResponse submitZip(@PathVariable("taskId") UUID taskId,
                                 @RequestParam("file") MultipartFile files);

    @GetMapping("/count/{submissionId}")
    int getTotalLines(@PathVariable("submissionId") UUID submissionId,
                      @RequestParam("filePath") String filePath);

    @Operation(
            summary = "Получить сдачу без файлов",
            description = "Получение метаданных последней сдачи студента без содержимого файлов"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Сдача успешно получена",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Сдача не найдена"
            )
    })
    @GetMapping("/meta/{taskId}")
    SubmissionResponse getSubmissionWithoutFiles(@PathVariable("taskId") UUID taskId,
                                                 @RequestParam("studentId") UUID studentId);

    @Operation(
            summary = "Получить все сдачи студента",
            description = "Получение списка последних сдач студента по всем задачам без содержимого файлов"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список сдач успешно получен"
            )
    })
    @GetMapping("/student/{studentId}")
    List<SubmissionResponse> getAllSubmissionsOfStudent(@PathVariable("studentId") UUID studentId);

    @Operation(summary = "Получить метаданные всех сдач студента без файлов")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список успешно получен")
    })
    @GetMapping("/student/{studentId}/meta")
    List<SubmissionResponse> getAllSubmissionsOfStudentMeta(@PathVariable("studentId") UUID studentId);

    @Operation(
            summary = "Выставить итоговую оценку",
            description = "Преподаватель выставляет итоговую оценку за последнюю версию сдачи"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Оценка успешно выставлена",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Оценка превышает максимально допустимую"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Задача или сдача не найдена"
            )
    })
    @PatchMapping("/score")
    SubmissionResponse giveFinalScore(@RequestBody FinalScoreRequest finalScoreRequest);

    @Operation(
            summary = "Получить файлы конкретной версии сдачи",
            description = "Получение всех файлов конкретной версии сдачи студента по задаче. " +
                    "Студент получает свою версию, преподаватель указывает studentId"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Файлы успешно получены",
                    content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Версия сдачи не найдена"
            )
    })
    @GetMapping("/file/{taskId}/version/{version}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    SubmissionResponse getSubmissionByVersion(
            @PathVariable("taskId") UUID taskId,
            @PathVariable("version") int version,
            @RequestParam(value = "studentId", required = false) UUID studentId
    );

}