package com.technokratos.agona.integration.repository;

import com.technokratos.agona.model.Task;
import com.technokratos.agona.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest(excludeAutoConfiguration = LiquibaseAutoConfiguration.class)
@Import(TaskRepository.class)
class TaskRepositoryIT {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldSaveAndFindTaskById() {
        Task saved = taskRepository.save(buildTask());

        Optional<Task> found = taskRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Test Task");
    }

    @Test
    void shouldReturnEmptyWhenTaskNotFound() {
        Optional<Task> found = taskRepository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void shouldReturnAllSavedTasks() {
        taskRepository.save(buildTask());
        taskRepository.save(buildTask());

        List<Task> tasks = taskRepository.findAll();

        assertThat(tasks).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void shouldUpdateExistingTask() {
        Task saved = taskRepository.save(buildTask());
        saved.setTitle("Updated Title");

        taskRepository.save(saved);

        Optional<Task> updated = taskRepository.findById(saved.getId());
        assertThat(updated).isPresent();
        assertThat(updated.get().getTitle()).isEqualTo("Updated Title");
    }

    @Test
    void shouldReturnExpiredUnprocessedTasks() {
        Task expired = buildTask();
        expired.setDeadline(LocalDateTime.now().minusDays(1));
        expired.setProcessed(false);
        taskRepository.save(expired);

        List<Task> result = taskRepository.findExpiredTasks(LocalDateTime.now());

        assertThat(result).anyMatch(t -> t.getId().equals(expired.getId()));
    }

    @Test
    void shouldReturnTasksExcludingGivenIds() {
        Task task1 = taskRepository.save(buildTask());
        Task task2 = taskRepository.save(buildTask());

        List<Task> result = taskRepository.findAllExcluding(List.of(task1.getId()));

        assertThat(result).noneMatch(t -> t.getId().equals(task1.getId()));
        assertThat(result).anyMatch(t -> t.getId().equals(task2.getId()));
    }

    @Test
    void shouldReturnAllTasksWhenExcludeListIsEmpty() {
        taskRepository.save(buildTask());

        List<Task> result = taskRepository.findAllExcluding(List.of());

        assertThat(result).isNotEmpty();
    }

    private Task buildTask() {
        return Task.builder()
                .title("Test Task")
                .description("Description")
                .deadline(LocalDateTime.now().plusDays(7))
                .reviewDeadline(LocalDateTime.now().plusDays(14))
                .maxScore(100)
                .processed(false)
                .build();
    }
}
