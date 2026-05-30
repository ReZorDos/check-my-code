package com.technokratos.agona.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.controller.SubmissionController;
import com.technokratos.agona.currentuser.CurrentUserFacade;
import com.technokratos.agona.currentuser.CurrentUserHolder;
import com.technokratos.agona.service.SubmissionService;
import com.technokratos.agona.service.SubmitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubmissionController.class)
class SubmissionControllerIT {

    private static final UUID CURRENT_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubmissionService submissionService;

    @MockBean
    private SubmitService submitService;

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
    void shouldReturnAllSubmissionsOfTask() throws Exception {
        UUID taskId = UUID.randomUUID();
        List<SubmissionResponse> responses = List.of(buildResponse(UUID.randomUUID(), UUID.randomUUID(), taskId));

        when(submissionService.getAllSubmissionsByTask(taskId)).thenReturn(responses);

        mockMvc.perform(get("/api/v1/submission/task/{taskId}", taskId)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturnAllSubmissionsOfStudent() throws Exception {
        UUID studentId = UUID.randomUUID();
        List<SubmissionResponse> responses = List.of(buildResponse(UUID.randomUUID(), studentId, UUID.randomUUID()));

        when(submissionService.getAllSubmissionsOfStudent(studentId)).thenReturn(responses);

        mockMvc.perform(get("/api/v1/submission/student/{studentId}", studentId)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldSubmitFilesAsStudent() throws Exception {
        UUID taskId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("files", "Solution.java", "text/plain", "class S {}".getBytes());
        SubmissionResponse response = buildResponse(UUID.randomUUID(), CURRENT_USER_ID, taskId);

        when(submitService.submitHomework(any(), any(), any())).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/submission/{taskId}", taskId)
                        .file(file)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnMetaByStudentId() throws Exception {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        SubmissionResponse response = buildResponse(UUID.randomUUID(), studentId, taskId);

        when(submissionService.getSubmissionWithoutFiles(taskId, studentId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/submission/meta/{taskId}", taskId)
                        .param("studentId", studentId.toString())
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId.toString()));
    }

    @Test
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/submission/task/{taskId}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    private SubmissionResponse buildResponse(UUID submissionId, UUID studentId, UUID taskId) {
        return SubmissionResponse.builder()
                .submissionId(submissionId)
                .studentId(studentId)
                .taskId(taskId)
                .fileCount(1)
                .build();
    }
}
