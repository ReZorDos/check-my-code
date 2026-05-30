package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.ReviewNotAvailableEvent;
import com.technokratos.agona.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewNotAvailableConsumerService {

    private final SubmissionService submissionService;

    @KafkaListener(
            topics = "${spring.kafka.topic.review-not-available-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "reviewNotAvailableKafkaListenerContainerFactory"
    )
    public void onReviewNotAvailable(ReviewNotAvailableEvent event) {
        log.info("Review not available for taskId={}. Marking submissions.", event.taskId());
        submissionService.markAsReviewNotAvailable(event.taskId());
    }
}
