package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.ReviewersCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AllocationReviewersProducerService {

    private final KafkaTemplate<String, ReviewersCreatedEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.reviewers-created-events}")
    private String TOPIC_NAME;

    public void send(ReviewersCreatedEvent createdEvent) {
        kafkaTemplate.send(TOPIC_NAME, createdEvent);
        log.info("Event about allocations events created. Topic: {}, taskId: {}", TOPIC_NAME, createdEvent.taskId());
    }

}