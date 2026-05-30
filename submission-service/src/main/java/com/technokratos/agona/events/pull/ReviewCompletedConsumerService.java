package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.ReviewCompletedEvent;
import com.technokratos.agona.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewCompletedConsumerService {

    private final SubmissionService submissionService;

    @KafkaListener(
            topics = "${spring.kafka.topic.review-completed-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "reviewCompletedKafkaListenerContainerFactory"
    )
    public void onReviewCompleted(ReviewCompletedEvent event) {
        log.info("All reviewers completed review for submissionId={}, round={}", event.submissionId(), event.round());
        submissionService.markAsReturned(event.submissionId());
    }

}
