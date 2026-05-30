package com.technokratos.agona.unit;

import com.technokratos.agona.api.dto.CreateCommentRequest;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.clients.SubmissionServiceClient;
import com.technokratos.agona.currentuser.UnauthenticatedUserException;
import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.events.push.CreateReviewProducerService;
import com.technokratos.agona.exception.LinesCommentValidationException;
import com.technokratos.agona.exception.ReviewAssignmentNotFoundException;
import com.technokratos.agona.exception.ReviewDeadlineExpiredException;
import com.technokratos.agona.mapper.ReviewAssignmentMapper;
import com.technokratos.agona.mapper.ReviewMapper;
import com.technokratos.agona.model.ReviewAssignment;
import com.technokratos.agona.model.ReviewComment;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.ReviewAssignmentRepository;
import com.technokratos.agona.repository.ReviewRepository;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import com.technokratos.agona.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private ReviewAssignmentRepository reviewAssignmentRepository;

    @Mock
    private SubmissionServiceClient submissionServiceClient;

    @Mock
    private TaskDeadlineRepository taskDeadlineRepository;

    @Mock
    private CreateReviewProducerService createReviewProducerService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void shouldAddCommentSuccessfully() {
        UUID reviewerId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        ReviewAssignment assignment = buildAssignment(assignmentId, reviewerId, UUID.randomUUID(), UUID.randomUUID(), 1);
        TaskDeadline taskDeadline = buildTaskDeadline(assignment.getTaskId(), LocalDateTime.now().plusDays(7));
        CreateCommentRequest request = new CreateCommentRequest(assignmentId, submissionId, "Solution.java", 1, 5, "Good work", null);
        ReviewComment savedComment = new ReviewComment();
        ReviewResponseDto dto = buildResponseDto(UUID.randomUUID(), assignmentId);

        when(reviewAssignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(taskDeadlineRepository.findByTaskId(assignment.getTaskId())).thenReturn(Optional.of(taskDeadline));
        when(submissionServiceClient.getTotalLines(submissionId, "Solution.java")).thenReturn(10);
        when(reviewRepository.save(any())).thenReturn(savedComment);
        when(reviewMapper.toDto(savedComment)).thenReturn(dto);

        ReviewResponseDto result = reviewService.addComment(reviewerId, request);

        assertThat(result).isEqualTo(dto);
        verify(reviewRepository).save(any(ReviewComment.class));
    }

    @Test
    void shouldThrowWhenReviewerIsNotAssignee() {
        UUID wrongReviewerId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        ReviewAssignment assignment = buildAssignment(assignmentId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1);
        CreateCommentRequest request = new CreateCommentRequest(assignmentId, UUID.randomUUID(), "file.java", 1, 5, "comment", null);

        when(reviewAssignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));

        assertThatThrownBy(() -> reviewService.addComment(wrongReviewerId, request))
                .isInstanceOf(UnauthenticatedUserException.class);
    }

    @Test
    void shouldThrowWhenReviewDeadlineExpiredOnAddComment() {
        UUID reviewerId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        ReviewAssignment assignment = buildAssignment(assignmentId, reviewerId, UUID.randomUUID(), UUID.randomUUID(), 1);
        TaskDeadline taskDeadline = buildTaskDeadline(assignment.getTaskId(), LocalDateTime.now().minusDays(1));
        CreateCommentRequest request = new CreateCommentRequest(assignmentId, UUID.randomUUID(), "file.java", 1, 5, "comment", null);

        when(reviewAssignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(taskDeadlineRepository.findByTaskId(assignment.getTaskId())).thenReturn(Optional.of(taskDeadline));

        assertThatThrownBy(() -> reviewService.addComment(reviewerId, request))
                .isInstanceOf(ReviewDeadlineExpiredException.class);
    }

    @Test
    void shouldThrowWhenCommentLinesAreInvalid() {
        UUID reviewerId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        ReviewAssignment assignment = buildAssignment(assignmentId, reviewerId, UUID.randomUUID(), UUID.randomUUID(), 1);
        TaskDeadline taskDeadline = buildTaskDeadline(assignment.getTaskId(), LocalDateTime.now().plusDays(7));
        CreateCommentRequest request = new CreateCommentRequest(assignmentId, submissionId, "file.java", 5, 100, "comment", null);

        when(reviewAssignmentRepository.findById(assignmentId)).thenReturn(Optional.of(assignment));
        when(taskDeadlineRepository.findByTaskId(assignment.getTaskId())).thenReturn(Optional.of(taskDeadline));
        when(submissionServiceClient.getTotalLines(submissionId, "file.java")).thenReturn(10);

        assertThatThrownBy(() -> reviewService.addComment(reviewerId, request))
                .isInstanceOf(LinesCommentValidationException.class);
    }

    @Test
    void shouldThrowAssignmentNotFoundOnCompleteReview() {
        UUID assignmentId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();

        when(reviewAssignmentRepository.findById(assignmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.completeReview(assignmentId, reviewerId))
                .isInstanceOf(ReviewAssignmentNotFoundException.class);
    }

    private ReviewAssignment buildAssignment(UUID id, UUID reviewerId, UUID authorId, UUID taskId, int round) {
        ReviewAssignment a = new ReviewAssignment();
        a.setReviewerId(reviewerId);
        a.setAuthorId(authorId);
        a.setTaskId(taskId);
        a.setRound(round);
        a.setStatus(AssignmentStatus.PENDING);
        a.setSubmissionId(UUID.randomUUID());
        return a;
    }

    private TaskDeadline buildTaskDeadline(UUID taskId, LocalDateTime reviewDeadline) {
        TaskDeadline t = new TaskDeadline();
        t.setTaskId(taskId);
        t.setReviewDeadline(reviewDeadline);
        return t;
    }

    private ReviewResponseDto buildResponseDto(UUID id, UUID assignmentId) {
        return ReviewResponseDto.builder()
                .id(id)
                .assignmentId(assignmentId)
                .content("Good work")
                .filePath("Solution.java")
                .startLine(1)
                .endLine(5)
                .round(1)
                .build();
    }
}
