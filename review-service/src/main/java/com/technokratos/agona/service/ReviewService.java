package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.CreateCommentRequest;
import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.api.dto.UserReviewingSubmissionResponseDto;
import com.technokratos.agona.clients.SubmissionServiceClient;
import com.technokratos.agona.currentuser.UnauthenticatedUserException;
import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.events.model.ReviewCompletedEvent;
import com.technokratos.agona.events.push.CreateReviewProducerService;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.mapper.ReviewAssignmentMapper;
import com.technokratos.agona.mapper.ReviewMapper;
import com.technokratos.agona.model.ReviewAssignment;
import com.technokratos.agona.model.ReviewComment;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.ReviewAssignmentRepository;
import com.technokratos.agona.repository.ReviewRepository;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final ReviewAssignmentRepository reviewAssignmentRepository;
    private final SubmissionServiceClient submissionServiceClient;
    private final TaskDeadlineRepository taskDeadlineRepository;
    private final CreateReviewProducerService createReviewProducerService;

    @Transactional
    public ReviewResponseDto addComment(UUID reviewerId, CreateCommentRequest request) {
        ReviewAssignment assignment = reviewAssignmentRepository
                .findById(request.assignmentId())
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(request.assignmentId()));

        if (!assignment.getReviewerId().equals(reviewerId)) {
            throw new UnauthenticatedUserException("Not your assignment");
        }

        TaskDeadline taskDeadline = taskDeadlineRepository
                .findByTaskId(assignment.getTaskId())
                .orElseThrow(() -> new TaskDeadlineNotFoundException(assignment.getTaskId()));

        if (taskDeadline.isDeleted()) {
            throw new TaskDeletedException(assignment.getTaskId());
        }

        if (LocalDateTime.now().isAfter(taskDeadline.getReviewDeadline())) {
            throw new ReviewDeadlineExpiredException();
        }

        int totalLines = submissionServiceClient
                .getTotalLines(request.submissionId(), request.filePath());

        if (request.startLine() < 1 || request.endLine() < request.startLine() || request.endLine() > totalLines) {
            throw new LinesCommentValidationException(totalLines);
        }

        ReviewComment parentComment = null;
        if (request.parentCommentId() != null) {
            parentComment = reviewRepository.findById(request.parentCommentId())
                    .filter(c -> c.getReviewAssignment().getId().equals(assignment.getId()))
                    .orElseThrow(() -> new CommentNotFoundException(request.parentCommentId()));
        }

        ReviewComment reviewComment = ReviewComment.builder()
                .filePath(request.filePath())
                .startLine(request.startLine())
                .endLine(request.endLine())
                .content(request.content())
                .round(assignment.getRound())
                .reviewAssignment(assignment)
                .parentComment(parentComment)
                .build();

        return reviewMapper.toDto(reviewRepository.save(reviewComment));
    }

    @Transactional
    public void completeReview(UUID assignmentId, UUID reviewerId) { //Тут не будет race condition?
        ReviewAssignment assignment = reviewAssignmentRepository
                .findById(assignmentId)
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(assignmentId));
        TaskDeadline taskDeadlineForComplete = taskDeadlineRepository
                .findByTaskId(assignment.getTaskId())
                .orElseThrow(() -> new TaskDeadlineNotFoundException(assignment.getTaskId()));

        if (taskDeadlineForComplete.isDeleted()) {
            throw new TaskDeletedException(assignment.getTaskId());
        }

        if (LocalDateTime.now().isAfter(taskDeadlineForComplete.getReviewDeadline())) {
            throw new ReviewDeadlineExpiredException();
        }

        if (!assignment.getReviewerId().equals(reviewerId)) {
            throw new ForbiddenException("Not your assignment");
        }

        if (assignment.getStatus() == AssignmentStatus.COMPLETED) {
            return;
        }

        assignment.setStatus(AssignmentStatus.COMPLETED);
        reviewAssignmentRepository.save(assignment);

        long completedCount = reviewAssignmentRepository
                .findByTaskIdAndAuthorIdAndRound(
                        assignment.getTaskId(),
                        assignment.getAuthorId(),
                        assignment.getRound()
                )
                .stream()
                .filter(a -> a.getStatus() == AssignmentStatus.COMPLETED)
                .count();

        if (completedCount == 1) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            createReviewProducerService.send(ReviewCompletedEvent.builder()
                                    .authorId(assignment.getAuthorId())
                                    .type("REVIEW_COMPLETED")
                                    .assignmentId(assignmentId)
                                    .submissionId(assignment.getSubmissionId())
                                    .round(assignment.getRound())
                                    .build());
                        }
                    }
            );
        }
    }

    @Transactional
    public ReviewResponseDto updateComment(UUID assignmentId, UUID commentId, UUID reviewerId, String content) {
        ReviewAssignment assignment = reviewAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(assignmentId));

        if (!assignment.getReviewerId().equals(reviewerId)) {
            throw new ForbiddenException("Not your assignment");
        }

        TaskDeadline taskDeadlineForUpdate = taskDeadlineRepository
                .findByTaskId(assignment.getTaskId())
                .orElseThrow(() -> new TaskDeadlineNotFoundException(assignment.getTaskId()));

        if (taskDeadlineForUpdate.isDeleted()) {
            throw new TaskDeletedException(assignment.getTaskId());
        }

        if (LocalDateTime.now().isAfter(taskDeadlineForUpdate.getReviewDeadline())) {
            throw new ReviewDeadlineExpiredException();
        }

        ReviewComment comment = reviewRepository.findById(commentId)
                .filter(c -> c.getReviewAssignment().getId().equals(assignmentId))
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        comment.setContent(content);
        return reviewMapper.toDto(reviewRepository.save(comment));
    }

}
