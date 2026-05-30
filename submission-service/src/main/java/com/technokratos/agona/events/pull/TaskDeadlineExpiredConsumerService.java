package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.TaskDeadlineExpiredEvent;
import com.technokratos.agona.service.SubmissionEventProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskDeadlineExpiredConsumerService {

    private final SubmissionEventProcessorService service;

    @KafkaListener(topics = "${spring.kafka.topic.task-expired-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(TaskDeadlineExpiredEvent taskDeadlineExpiredEvent) {
        /*
        if (processedEventRepository.existsById(event.getAggregateId())) {
            return;
        }
         */
        service.convertSubmissionsToEvent(taskDeadlineExpiredEvent);
        log.info("Convert taskInfo to event for reviewers, taskId: {}", taskDeadlineExpiredEvent.taskId());
    }

}
