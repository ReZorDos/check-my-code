package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.ResubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResubmittedEventProducerService {

    private final KafkaTemplate<String, ResubmittedEvent> resubmittedEventKafkaTemplate;

    @Value("${spring.kafka.topic.submission-resubmitted}")
    private String TOPIC_NAME;

    public void send(ResubmittedEvent event) {
        resubmittedEventKafkaTemplate.send(TOPIC_NAME, event.taskId().toString(), event);
        log.info("Resubmitted event sent. Topic: {}, taskId: {}, submissionId: {}",
                TOPIC_NAME, event.taskId(), event.newSubmissionId());
    }
}
