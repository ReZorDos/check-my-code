package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.ReviewCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateReviewProducerService {

    private final KafkaTemplate<String, ReviewCompletedEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.review-completed-events}")
    private String TOPIC_NAME;

    public void send(ReviewCompletedEvent event) {
        kafkaTemplate.send(TOPIC_NAME, event.assignmentId().toString(), event);
        log.info("Sent ReviewCompletedEvent for assignmentId={}", event.assignmentId());
    }
}
