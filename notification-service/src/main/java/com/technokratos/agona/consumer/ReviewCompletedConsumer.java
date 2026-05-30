package com.technokratos.agona.consumer;

import com.technokratos.agona.events.model.ReviewCompletedEvent;
import com.technokratos.agona.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReviewCompletedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${kafka.topics.review-completed}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ReviewCompletedEvent event) {
        log.info("Received review.completed event: authorId={}", event.authorId());
        notificationService.processReviewCompleted(event);
    }
}
