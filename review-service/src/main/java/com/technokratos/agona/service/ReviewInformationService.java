package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.api.dto.UserReviewingSubmissionResponseDto;
import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.exception.CommentNotFoundException;
import com.technokratos.agona.exception.ReviewAssignmentNotFoundException;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

@Service
@RequiredArgsConstructor
public class ReviewInformationService {

    private final ReviewAssignmentMapper reviewAssignmentMapper;
    private final ReviewAssignmentRepository reviewAssignmentRepository;
    private final ReviewRepository reviewRepository;
    private final TaskDeadlineRepository taskDeadlineRepository;
    private final ReviewMapper reviewMapper;

    public List<ReviewResponseDto> getCommentsByAssignment(UUID assignmentId, UUID userId) {
        ReviewAssignment assignment = reviewAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(assignmentId));

        if (!assignment.getReviewerId().equals(userId) && !assignment.getAuthorId().equals(userId)) {
            throw new ForbiddenException("Access denied");
        }

        List<ReviewComment> allComments = reviewRepository.findAllWithDescendantsByAssignmentId(assignmentId);
        Map<UUID, List<ReviewComment>> childrenMap = buildChildrenMap(allComments);

        return allComments.stream()
                .filter(c -> c.getParentComment() == null)
                .map(root -> buildTree(root, childrenMap))
                .toList();
    }

    public List<ReviewResponseDto> getRootCommentsFlatByAssignment(UUID assignmentId, UUID userId) {
        ReviewAssignment assignment = reviewAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(assignmentId));

        if (!assignment.getReviewerId().equals(userId) && !assignment.getAuthorId().equals(userId)) {
            throw new ForbiddenException("Access denied");
        }

        return reviewRepository.findRootCommentsFlatByAssignmentId(assignmentId)
                .stream()
                .map(reviewMapper::toDtoFlat)
                .toList();
    }

    public ReviewResponseDto getCommentWithReplies(UUID assignmentId, UUID commentId, UUID userId) {
        ReviewAssignment assignment = reviewAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ReviewAssignmentNotFoundException(assignmentId));

        if (!assignment.getReviewerId().equals(userId) && !assignment.getAuthorId().equals(userId)) {
            throw new ForbiddenException("Access denied");
        }

        List<ReviewComment> subtree = reviewRepository.findWithDescendantsById(commentId);
        if (subtree.isEmpty()) {
            throw new CommentNotFoundException(commentId);
        }

        ReviewComment root = subtree.stream()
                .filter(c -> c.getId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        if (!root.getReviewAssignment().getId().equals(assignmentId)) {
            throw new ForbiddenException("Comment does not belong to this assignment");
        }

        Map<UUID, List<ReviewComment>> childrenMap = buildChildrenMap(subtree);
        return buildTree(root, childrenMap);
    }

    private ReviewResponseDto buildTree(ReviewComment comment, Map<UUID, List<ReviewComment>> childrenMap) {
        List<ReviewResponseDto> replies = childrenMap
                .getOrDefault(comment.getId(), List.of())
                .stream()
                .map(child -> buildTree(child, childrenMap))
                .toList();

        return ReviewResponseDto.builder()
                .id(comment.getId())
                .assignmentId(comment.getReviewAssignment().getId())
                .filePath(comment.getFilePath())
                .startLine(comment.getStartLine())
                .endLine(comment.getEndLine())
                .content(comment.getContent())
                .round(comment.getRound())
                .createdAt(comment.getCreatedAt())
                .replies(replies)
                .build();
    }

    private Map<UUID, List<ReviewComment>> buildChildrenMap(List<ReviewComment> flatList) {
        return flatList.stream()
                .filter(c -> c.getParentComment() != null)
                .collect(groupingBy(c -> c.getParentComment().getId()));
    }

    public List<ReviewAssignmentDto> getMySubmissionReviews(UUID authorId) {
        return reviewAssignmentMapper.toDto(
                reviewAssignmentRepository.findByAuthorId(authorId)
        );
    }

    public List<ReviewAssignmentDto> getAssignmentsByRound(UUID taskId, UUID authorId, int round, UUID currentUserId) {
        List<ReviewAssignment> assignments =
                reviewAssignmentRepository.findByTaskIdAndAuthorIdAndRound(taskId, authorId, round);

        checkAccessToRound(assignments, authorId, currentUserId);

        return reviewAssignmentMapper.toDto(assignments);
    }

    public List<ReviewAssignmentDto> getLatestRoundAssignments(UUID taskId, UUID authorId, UUID currentUserId) {
        int latestRound = reviewAssignmentRepository
                .findMaxRoundByTaskIdAndAuthorId(taskId, authorId)
                .orElse(0);

        List<ReviewAssignment> assignments =
                reviewAssignmentRepository.findByTaskIdAndAuthorIdAndRound(taskId, authorId, latestRound);

        checkAccessToRound(assignments, authorId, currentUserId);

        return reviewAssignmentMapper.toDto(assignments);
    }

    private void checkAccessToRound(List<ReviewAssignment> assignments, UUID authorId, UUID currentUserId) {
        if (currentUserId.equals(authorId)) {
            return;
        }
        boolean isReviewer = assignments.stream()
                .anyMatch(a -> a.getReviewerId().equals(currentUserId));
        if (!isReviewer) {
            throw new ForbiddenException("Access denied: you are not the author or a reviewer for this round");
        }
    }

    public List<UserReviewingSubmissionResponseDto> getSubmissionsToReview(UUID reviewerId, AssignmentStatus status) {
        List<ReviewAssignment> assignments = status != null
                ? reviewAssignmentRepository.findByReviewerIdAndStatus(reviewerId, status)
                : reviewAssignmentRepository.findByReviewerId(reviewerId);

        Set<UUID> taskIds = assignments.stream()
                .map(ReviewAssignment::getTaskId)
                .collect(Collectors.toSet());

        Map<UUID, LocalDateTime> deadlineByTaskId = taskDeadlineRepository.findByTaskIdIn(taskIds)
                .stream()
                .collect(Collectors.toMap(TaskDeadline::getTaskId, TaskDeadline::getReviewDeadline));

        return assignments.stream()
                .map(a -> UserReviewingSubmissionResponseDto.builder()
                        .reviewId(a.getId())
                        .taskId(a.getTaskId())
                        .submissionId(a.getSubmissionId())
                        .authorId(a.getAuthorId())
                        .status(a.getStatus().name())
                        .round(a.getRound())
                        .deadline(deadlineByTaskId.get(a.getTaskId()))
                        .build()
                )
                .toList();
    }

}
