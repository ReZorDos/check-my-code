package com.technokratos.agona.unit;

import com.technokratos.agona.api.dto.PageResponseDto;
import com.technokratos.agona.api.dto.SubmissionMetaDto;
import com.technokratos.agona.api.dto.TaskRequestDto;
import com.technokratos.agona.api.dto.TaskResponseDto;
import com.technokratos.agona.api.dto.TaskUpdateDto;
import com.technokratos.agona.client.SubmissionServiceClient;
import com.technokratos.agona.events.model.TaskCreatedEvent;
import com.technokratos.agona.events.push.TaskProducerService;
import com.technokratos.agona.exception.TaskNotFoundException;
import com.technokratos.agona.mapper.TaskMapper;
import com.technokratos.agona.model.Task;
import com.technokratos.agona.repository.TaskRepository;
import com.technokratos.agona.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private TaskProducerService taskProducerService;

    @Mock
    private SubmissionServiceClient submissionServiceClient;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldReturnDtoWhenTaskExists() {
        UUID id = UUID.randomUUID();
        Task task = buildTask(id);
        TaskResponseDto dto = buildResponseDto(id);

        when(taskRepository.findById(id)).thenReturn(Optional.of(task));
        when(taskMapper.toDto(task)).thenReturn(dto);

        TaskResponseDto result = taskService.getById(id);

        assertThat(result).isEqualTo(dto);
        verify(taskRepository).findById(id);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenTaskDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(taskRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(id))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void shouldReturnAllMappedTasks() {
        List<Task> tasks = List.of(buildTask(UUID.randomUUID()), buildTask(UUID.randomUUID()));
        List<TaskResponseDto> dtos = tasks.stream().map(t -> buildResponseDto(t.getId())).toList();

        when(taskRepository.findAll()).thenReturn(tasks);
        when(taskMapper.toDto(tasks)).thenReturn(dtos);

        List<TaskResponseDto> result = taskService.getAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldReturnPageWithCorrectMetadata() {
        List<Task> tasks = List.of(buildTask(UUID.randomUUID()));
        List<TaskResponseDto> dtos = List.of(buildResponseDto(tasks.get(0).getId()));

        when(taskRepository.findAllPaginated(null, null, 0, 10)).thenReturn(tasks);
        when(taskRepository.count(null, null)).thenReturn(1L);
        when(taskMapper.toDto(tasks)).thenReturn(dtos);

        PageResponseDto<TaskResponseDto> result = taskService.getAllPaginated(0, 10, null, null);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void shouldSaveTaskAndSendEventOnCreate() {
        UUID id = UUID.randomUUID();
        TaskRequestDto request = buildRequestDto();
        Task task = buildTask(id);

        when(taskMapper.toEntity(request)).thenReturn(task);
        when(taskRepository.save(task)).thenReturn(task);

        UUID result = taskService.create(request);

        assertThat(result).isEqualTo(id);
        verify(taskRepository).save(task);
        verify(taskProducerService).send(any(TaskCreatedEvent.class));
    }

    @Test
    void shouldUpdateTaskAndSendEventOnUpdate() {
        UUID id = UUID.randomUUID();
        Task task = buildTask(id);
        TaskUpdateDto updateDto = TaskUpdateDto.builder().title("Updated Title").build();
        TaskResponseDto responseDto = buildResponseDto(id);

        when(taskRepository.findById(id)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toDto(task)).thenReturn(responseDto);

        TaskResponseDto result = taskService.update(id, updateDto);

        assertThat(result).isEqualTo(responseDto);
        verify(taskMapper).updateEntity(updateDto, task);
        verify(taskProducerService).send(any(TaskCreatedEvent.class));
    }

    @Test
    void shouldThrowTaskNotFoundExceptionOnUpdateWhenTaskDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(taskRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.update(id, new TaskUpdateDto()))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void shouldDeleteTaskWhenItExists() {
        UUID id = UUID.randomUUID();
        Task task = buildTask(id);

        when(taskRepository.findById(id)).thenReturn(Optional.of(task));

        taskService.delete(id);

        verify(taskRepository).softDelete(task);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionOnDeleteWhenTaskDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(taskRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.delete(id))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void shouldReturnOnlyUnsubmittedTasks() {
        UUID studentId = UUID.randomUUID();
        UUID submittedTaskId = UUID.randomUUID();

        List<SubmissionMetaDto> submissions = List.of(new SubmissionMetaDto(submittedTaskId));
        List<Task> unsubmittedTasks = List.of(buildTask(UUID.randomUUID()));
        List<TaskResponseDto> dtos = unsubmittedTasks.stream()
                .map(t -> buildResponseDto(t.getId()))
                .toList();

        when(submissionServiceClient.getSubmissionsMetaByStudent(studentId)).thenReturn(submissions);
        when(taskRepository.findAllExcluding(List.of(submittedTaskId))).thenReturn(unsubmittedTasks);
        when(taskMapper.toDto(unsubmittedTasks)).thenReturn(dtos);

        List<TaskResponseDto> result = taskService.getUnsubmittedTasks(studentId);

        assertThat(result).hasSize(1);
        verify(taskRepository).findAllExcluding(List.of(submittedTaskId));
    }

    private Task buildTask(UUID id) {
        return Task.builder()
                .id(id)
                .title("Test Task")
                .description("Some description")
                .deadline(LocalDateTime.now().plusDays(7))
                .reviewDeadline(LocalDateTime.now().plusDays(14))
                .maxScore(100)
                .processed(false)
                .build();
    }

    private TaskResponseDto buildResponseDto(UUID id) {
        return TaskResponseDto.builder()
                .id(id)
                .title("Test Task")
                .description("Some description")
                .maxScore(100)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private TaskRequestDto buildRequestDto() {
        return TaskRequestDto.builder()
                .title("TASK-1")
                .description("Some description")
                .deadline(LocalDateTime.now().plusDays(7))
                .reviewDeadline(LocalDateTime.now().plusDays(14))
                .maxScore(100)
                .build();
    }
}
