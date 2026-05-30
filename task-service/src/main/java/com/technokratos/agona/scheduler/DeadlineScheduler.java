package com.technokratos.agona.scheduler;

import com.technokratos.agona.model.OutboxTaskEvent;
import com.technokratos.agona.model.Task;
import com.technokratos.agona.repository.OutboxRepository;
import com.technokratos.agona.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeadlineScheduler {

    private final TaskRepository taskRepository;
    private final OutboxRepository outboxRepository;

    @Scheduled(fixedDelay = 30_000)
    @Transactional
    public void checkDeadline() {
        List<Task> tasks = taskRepository.findExpiredTasks(LocalDateTime.now());
        for (Task task : tasks) {
            outboxRepository.save(OutboxTaskEvent.builder()
                            .taskId(task.getId())
                            .deadline(task.getDeadline())
                            .reviewDeadline(task.getReviewDeadline())
                            .maxScore(task.getMaxScore())
                            .build());
            task.setProcessed(true);
            taskRepository.save(task);
        }
    }

}
