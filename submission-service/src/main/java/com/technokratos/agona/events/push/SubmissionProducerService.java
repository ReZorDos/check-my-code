package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.SubmissionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionProducerService {

    private final KafkaTemplate<String, SubmissionCreatedEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.submission-events}")
    private String TOPIC_NAME;

    public void sendSubmissionCreatedEvent(SubmissionCreatedEvent event) {
        kafkaTemplate.send(TOPIC_NAME, event);
        log.info("Event was send to Kafka. Topic: {}, submissionId: {}", TOPIC_NAME, event.submissionId());
    }

}
