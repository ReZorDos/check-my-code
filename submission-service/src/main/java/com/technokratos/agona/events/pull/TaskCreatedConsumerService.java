package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.TaskCreatedEvent;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskCreatedConsumerService {

    private final TaskDeadlineRepository taskDeadlineRepository;

    @KafkaListener(
            topics = "${spring.kafka.topic.task-created-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "taskCreatedKafkaListenerContainerFactory"
    )
    public void listen(TaskCreatedEvent event) {
        taskDeadlineRepository.findByTaskId(event.taskId()).ifPresentOrElse(
                existing -> {
                    existing.setDeadline(event.deadline());
                    existing.setReviewDeadline(event.reviewDeadline());
                    existing.setMaxScore(event.maxScore());
                    existing.setDeleted(event.deleted());
                    taskDeadlineRepository.save(existing);
                },
                () -> taskDeadlineRepository.save(TaskDeadline.builder()
                        .taskId(event.taskId())
                        .deadline(event.deadline())
                        .reviewDeadline(event.reviewDeadline())
                        .maxScore(event.maxScore())
                        .deleted(event.deleted())
                        .build())
        );
        log.info("Saved task deadlines for taskId: {}", event.taskId());
    }
}
