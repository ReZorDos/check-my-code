package com.technokratos.agona.controller;

import com.technokratos.agona.api.ReviewApi;
import com.technokratos.agona.api.dto.CreateCommentRequest;
import com.technokratos.agona.api.dto.ReviewAssignmentDto;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.api.dto.UpdateCommentRequest;
import com.technokratos.agona.api.dto.UserReviewingSubmissionResponseDto;
import com.technokratos.agona.currentuser.CurrentUser;
import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.service.ReviewInformationService;
import com.technokratos.agona.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReviewController implements ReviewApi {

    private final ReviewService reviewService;
    private final ReviewInformationService reviewInformationService;

    @Override
    public List<ReviewResponseDto> getReview(UUID assignmentId) {
        return reviewInformationService.getCommentsByAssignment(assignmentId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public ReviewResponseDto createComment(CreateCommentRequest createCommentRequest) {
        return reviewService.addComment(CurrentUser.currentIdAsUuid(), createCommentRequest);
    }

    @Override
    public void completeReview(UUID assignmentId) {
        reviewService.completeReview(assignmentId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public List<UserReviewingSubmissionResponseDto> getSubmissionsToReview(AssignmentStatus status) {
        return reviewInformationService.getSubmissionsToReview(CurrentUser.currentIdAsUuid(), status);
    }

    @Override
    public List<ReviewAssignmentDto> getMySubmissionReviews() {
        return reviewInformationService.getMySubmissionReviews(CurrentUser.currentIdAsUuid());
    }

    @Override
    public ReviewResponseDto updateComment(UUID assignmentId, UUID commentId, UpdateCommentRequest request) {
        return reviewService.updateComment(assignmentId, commentId, CurrentUser.currentIdAsUuid(), request.content());
    }

    @Override
    public List<ReviewResponseDto> getRootComments(UUID assignmentId) {
        return reviewInformationService.getRootCommentsFlatByAssignment(assignmentId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public ReviewResponseDto getCommentWithReplies(UUID assignmentId, UUID commentId) {
        return reviewInformationService.getCommentWithReplies(assignmentId, commentId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public List<ReviewAssignmentDto> getLatestRoundAssignments(UUID taskId, UUID authorId) {
        return reviewInformationService.getLatestRoundAssignments(taskId, authorId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public List<ReviewAssignmentDto> getAssignmentsByRound(UUID taskId, UUID authorId, int round) {
        return reviewInformationService.getAssignmentsByRound(taskId, authorId, round, CurrentUser.currentIdAsUuid());
    }
}
