package com.technokratos.agona.scheduler;

import com.technokratos.agona.events.model.TaskDeadlineExpiredEvent;
import com.technokratos.agona.mapper.OutboxMapper;
import com.technokratos.agona.model.OutboxTaskEvent;
import com.technokratos.agona.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay {

    private final OutboxRepository outboxRepository;
    private final OutboxMapper outboxMapper;
    private final KafkaTemplate<String, TaskDeadlineExpiredEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.task-expired-events}")
    private String TOPIC_NAME;

    @Scheduled(fixedDelay = 30_000)
    public void relay() {
        List<OutboxTaskEvent> outboxTaskEvents = outboxRepository.findBySentFalseOrderByCreatedAtAsc();
        for (OutboxTaskEvent outboxTaskEvent : outboxTaskEvents) {
            TaskDeadlineExpiredEvent taskDeadlineExpiredEvent = outboxMapper.toTaskDeadlineEvent(outboxTaskEvent);
            kafkaTemplate.send(TOPIC_NAME, taskDeadlineExpiredEvent)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            outboxTaskEvent.setSent(true);
                            outboxRepository.save(outboxTaskEvent);
                        }
                    });
            log.info("Task with expired deadline was sent. Topic: {}, taskId = {}", TOPIC_NAME, taskDeadlineExpiredEvent.taskId());
        }
    }
}
