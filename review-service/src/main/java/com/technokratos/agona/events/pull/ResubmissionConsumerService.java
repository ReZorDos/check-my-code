package com.technokratos.agona.events.pull;

import com.technokratos.agona.events.model.ResubmittedEvent;
import com.technokratos.agona.service.ReviewAssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResubmissionConsumerService {

    private final ReviewAssignmentService reviewAssignmentService;

    @KafkaListener(topics = "${spring.kafka.topic.submission-resubmitted}", groupId = "${spring.kafka.consumer.group-id}")
    public void onResubmit(ResubmittedEvent event) {
        reviewAssignmentService.resubmit(event);
        log.info("Resubmit reviewers for new version, submissionId: {}", event.newSubmissionId());
    }

}
