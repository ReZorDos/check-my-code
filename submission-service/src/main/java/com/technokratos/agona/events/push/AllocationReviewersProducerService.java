package com.technokratos.agona.events.push;

import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AllocationReviewersProducerService {

    private final KafkaTemplate<String, ReviewersAllocatedEvent> kafkaTemplate;

    @Value("${spring.kafka.topic.review-events}")
    private String TOPIC_NAME;

    public void send(ReviewersAllocatedEvent reviewersAllocatedEvent) {
        kafkaTemplate.send(TOPIC_NAME, reviewersAllocatedEvent);
        log.info("General information for reviewers has been sent, taskId = {}", reviewersAllocatedEvent.taskId());
    }

}
