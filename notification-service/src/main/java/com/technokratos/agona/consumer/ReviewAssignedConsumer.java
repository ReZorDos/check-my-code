package com.technokratos.agona.consumer;

import com.technokratos.agona.events.model.ReviewersAssignedEvent;
import com.technokratos.agona.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReviewAssignedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${kafka.topics.reviewers-assigned}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ReviewersAssignedEvent event) {
        log.info("Received reviewers.assigned event for taskId={}", event.taskId());
        notificationService.processReviewersAssigned(event);
    }
}
