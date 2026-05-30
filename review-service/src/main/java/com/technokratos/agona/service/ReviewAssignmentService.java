package com.technokratos.agona.service;

import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.events.model.ResubmittedEvent;
import com.technokratos.agona.events.model.ReviewNotAvailableEvent;
import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import com.technokratos.agona.events.model.ReviewersCreatedEvent;
import com.technokratos.agona.events.model.SubmissionInfo;
import com.technokratos.agona.events.push.AllocationReviewersProducerService;
import com.technokratos.agona.events.push.ReviewNotAvailableProducerService;
import lombok.extern.slf4j.Slf4j;
import com.technokratos.agona.mapper.ReviewAssignmentMapper;
import com.technokratos.agona.model.ReviewAssignment;
import com.technokratos.agona.repository.ReviewAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewAssignmentService {

    private final ReviewAssignmentRepository reviewAssignmentRepository;
    private final AllocationReviewersProducerService allocationReviewersProducerService;
    private final ReviewNotAvailableProducerService reviewNotAvailableProducerService;
    private final ReviewAssignmentMapper mapper;

    @Transactional
    public List<ReviewAssignment> allocateReviewers(ReviewersAllocatedEvent event) {
        List<SubmissionInfo> submissions = event.submissions();
        int n = submissions.size();

        if (n < 3) {
            log.warn("Not enough submissions for review allocation. taskId={}, count={}. Minimum 3 required.",
                    event.taskId(), n);
            reviewNotAvailableProducerService.send(ReviewNotAvailableEvent.builder()
                    .taskId(event.taskId())
                    .build());
            return Collections.emptyList();
        }

        Map<UUID, UUID> userToSubmission = submissions.stream()
                .collect(toMap(SubmissionInfo::userId, SubmissionInfo::submissionId));

        List<UUID> shuffled = new ArrayList<>(userToSubmission.keySet());
        Collections.shuffle(shuffled);

        List<ReviewAssignment> reviews = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            UUID reviewer = shuffled.get(i);
            for (int k = 1; k <= 2; k++) {
                UUID reviewee = shuffled.get((i + k) % n);
                ReviewAssignment review = ReviewAssignment.builder()
                        .taskId(event.taskId())
                        .reviewerId(reviewer)
                        .authorId(reviewee)
                        .submissionId(userToSubmission.get(reviewee))
                        .status(AssignmentStatus.PENDING)
                        .build();
                reviews.add(review);
            }
        }

        reviewAssignmentRepository.saveAll(reviews);

        ReviewersCreatedEvent createdEvent = ReviewersCreatedEvent.builder()
                .taskId(event.taskId())
                .reviewDeadline(event.reviewDeadline())
                .reviews(mapper.toDto(reviews))
                .build();
        allocationReviewersProducerService.send(createdEvent);

        return reviews;
    }

    @Transactional
    public void resubmit(ResubmittedEvent event) {
        List<ReviewAssignment> assignments = reviewAssignmentRepository
                .findByTaskIdAndAuthorId(event.taskId(), event.authorId());

        assignments.forEach(a -> {
            a.setSubmissionId(event.newSubmissionId());
            a.setRound(a.getRound() + 1);
            a.setStatus(AssignmentStatus.PENDING);
        });

        reviewAssignmentRepository.saveAll(assignments);
    }

}
