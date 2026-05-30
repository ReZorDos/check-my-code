package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import com.technokratos.agona.service.ReviewAssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AllocationReviewersConsumerService {

    private final ReviewAssignmentService reviewAssignmentService;

    @KafkaListener(topics = "${spring.kafka.topic.review-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(ReviewersAllocatedEvent reviewersAllocatedEvent) {
        log.info("Listen event from Kafka, taskId = {}", reviewersAllocatedEvent.taskId());
        reviewAssignmentService.allocateReviewers(reviewersAllocatedEvent);
    }

}
