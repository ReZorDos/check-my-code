package com.technokratos.agona.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.api.dto.CreateCommentRequest;
import com.technokratos.agona.api.dto.ReviewResponseDto;
import com.technokratos.agona.api.dto.UserReviewingSubmissionResponseDto;
import com.technokratos.agona.controller.ReviewController;
import com.technokratos.agona.currentuser.CurrentUserFacade;
import com.technokratos.agona.currentuser.CurrentUserHolder;
import com.technokratos.agona.exception.ReviewAssignmentNotFoundException;
import com.technokratos.agona.service.ReviewInformationService;
import com.technokratos.agona.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
class ReviewControllerIT {

    private static final UUID CURRENT_USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private ReviewInformationService reviewInformationService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private CurrentUserFacade currentUserFacade;

    @BeforeEach
    void setUp() {
        CurrentUserHolder.setFacade(currentUserFacade);
        when(currentUserFacade.currentIdAsUuid()).thenReturn(CURRENT_USER_ID);
    }

    @Test
    void shouldReturnCommentsForAssignment() throws Exception {
        UUID assignmentId = UUID.randomUUID();
        List<ReviewResponseDto> comments = List.of(buildResponseDto(UUID.randomUUID(), assignmentId));

        when(reviewInformationService.getCommentsByAssignment(eq(assignmentId), any()))
                .thenReturn(comments);

        mockMvc.perform(get("/api/v1/review/{assignmentId}", assignmentId)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturn404WhenAssignmentNotFound() throws Exception {
        UUID assignmentId = UUID.randomUUID();

        when(reviewInformationService.getCommentsByAssignment(eq(assignmentId), any()))
                .thenThrow(new ReviewAssignmentNotFoundException(assignmentId));

        mockMvc.perform(get("/api/v1/review/{assignmentId}", assignmentId)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateComment() throws Exception {
        UUID assignmentId = UUID.randomUUID();
        CreateCommentRequest request = new CreateCommentRequest(
                assignmentId, UUID.randomUUID(), "Solution.java", 1, 5, "Good work", null
        );
        ReviewResponseDto response = buildResponseDto(UUID.randomUUID(), assignmentId);

        when(reviewService.addComment(any(), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assignmentId").value(assignmentId.toString()));
    }

    @Test
    void shouldReturnSubmissionsToReview() throws Exception {
        List<UserReviewingSubmissionResponseDto> result = List.of(buildUserReviewDto(UUID.randomUUID()));

        when(reviewInformationService.getSubmissionsToReview(any(), any())).thenReturn(result);

        mockMvc.perform(get("/api/v1/review/my-reviews")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/review/{assignmentId}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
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

    private UserReviewingSubmissionResponseDto buildUserReviewDto(UUID reviewId) {
        return UserReviewingSubmissionResponseDto.builder()
                .reviewId(reviewId)
                .taskId(UUID.randomUUID())
                .submissionId(UUID.randomUUID())
                .authorId(UUID.randomUUID())
                .status("PENDING")
                .round(1)
                .build();
    }
}
