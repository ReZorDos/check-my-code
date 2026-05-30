package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.PageResponseDto;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final TaskProducerService taskProducerService;
    private final SubmissionServiceClient submissionServiceClient;

    public List<TaskResponseDto> getUnsubmittedTasks(UUID studentId) {
        List<UUID> submittedTaskIds = submissionServiceClient.getSubmissionsMetaByStudent(studentId)
                .stream()
                .map(dto -> dto.taskId())
                .toList();
        return taskMapper.toDto(taskRepository.findAllExcluding(submittedTaskIds));
    }

    public TaskResponseDto getById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return taskMapper.toDto(task);
    }

    public List<TaskResponseDto> getAll() {
        List<Task> tasks = taskRepository.findAll();
        return taskMapper.toDto(tasks);
    }

    public PageResponseDto<TaskResponseDto> getAllPaginated(int page, int size, LocalDate deadlineFrom, LocalDate deadlineTo) {
        LocalDateTime from = deadlineFrom != null ? deadlineFrom.atStartOfDay() : null;
        LocalDateTime to = deadlineTo != null ? deadlineTo.atTime(LocalTime.MAX) : null;

        List<Task> tasks = taskRepository.findAllPaginated(from, to, page, size);
        long total = taskRepository.count(from, to);
        int totalPages = (int) Math.ceil((double) total / size);

        return PageResponseDto.<TaskResponseDto>builder()
                .content(taskMapper.toDto(tasks))
                .page(page)
                .size(size)
                .totalElements(total)
                .totalPages(totalPages)
                .build();
    }

    @Transactional
    public UUID create(TaskRequestDto taskRequestDto) {
        Task task = taskRepository.save(taskMapper.toEntity(taskRequestDto));
        taskProducerService.send(TaskCreatedEvent.builder()
                .taskId(task.getId())
                .deadline(task.getDeadline())
                .reviewDeadline(task.getReviewDeadline())
                .maxScore(task.getMaxScore())
                .deleted(false)
                .build());
        return task.getId();
    }

    @Transactional
    public TaskResponseDto update(UUID id, TaskUpdateDto taskUpdateDto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskMapper.updateEntity(taskUpdateDto, task);
        Task updateTask = taskRepository.save(task);
        taskProducerService.send(TaskCreatedEvent.builder()
                .taskId(updateTask.getId())
                .deadline(updateTask.getDeadline())
                .reviewDeadline(updateTask.getReviewDeadline())
                .maxScore(updateTask.getMaxScore())
                .deleted(false)
                .build());
        return taskMapper.toDto(updateTask);
    }

    @Transactional
    public void delete(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskRepository.softDelete(task);
        taskProducerService.send(TaskCreatedEvent.builder()
                .taskId(task.getId())
                .deadline(task.getDeadline())
                .reviewDeadline(task.getReviewDeadline())
                .maxScore(task.getMaxScore())
                .deleted(true)
                .build());
    }

}
