package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.TaskCreatedEvent;
import com.technokratos.agona.events.model.TaskDeadlineExpiredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskProducerService {

    private final KafkaTemplate<String, TaskCreatedEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.task-created-events}")
    private String TOPIC_NAME;

    public void send(TaskCreatedEvent taskCreatedEvent) {
        kafkaTemplate.send(TOPIC_NAME, taskCreatedEvent);
        log.info("Created task was sent. Topic: {}, taskId = {}", TOPIC_NAME, taskCreatedEvent.taskId());
    }
}
