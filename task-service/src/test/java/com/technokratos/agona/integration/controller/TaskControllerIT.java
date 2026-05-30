package com.technokratos.agona.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.api.dto.PageResponseDto;
import com.technokratos.agona.api.dto.TaskRequestDto;
import com.technokratos.agona.api.dto.TaskResponseDto;
import com.technokratos.agona.controller.TaskController;
import com.technokratos.agona.exception.TaskNotFoundException;
import com.technokratos.agona.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturnTaskById() throws Exception {
        UUID id = UUID.randomUUID();
        TaskResponseDto dto = buildResponseDto(id);

        when(taskService.getById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/tasks/{id}", id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void shouldReturn404WhenTaskNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(taskService.getById(id)).thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(get("/api/v1/tasks/{id}", id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllTasks() throws Exception {
        List<TaskResponseDto> dtos = List.of(buildResponseDto(UUID.randomUUID()));

        when(taskService.getAll()).thenReturn(dtos);

        mockMvc.perform(get("/api/v1/tasks")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldCreateTaskAsTeacher() throws Exception {
        UUID id = UUID.randomUUID();
        TaskRequestDto request = buildRequestDto();

        when(taskService.create(any())).thenReturn(id);

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldDeleteTaskAsTeacher() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/tasks/{id}", id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isNoContent());

        verify(taskService).delete(id);
    }

    @Test
    void shouldUpdateTaskAsTeacher() throws Exception {
        UUID id = UUID.randomUUID();
        TaskResponseDto responseDto = buildResponseDto(id);

        when(taskService.update(eq(id), any())).thenReturn(responseDto);

        mockMvc.perform(patch("/api/v1/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\"}")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void shouldReturnPaginatedTasks() throws Exception {
        PageResponseDto<TaskResponseDto> page = PageResponseDto.<TaskResponseDto>builder()
                .content(List.of(buildResponseDto(UUID.randomUUID())))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(taskService.getAllPaginated(eq(0), eq(10), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/tasks/paginated")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isUnauthorized());
    }

    private TaskResponseDto buildResponseDto(UUID id) {
        return TaskResponseDto.builder()
                .id(id)
                .title("Test Task")
                .description("Some description")
                .maxScore(100)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private TaskRequestDto buildRequestDto() {
        return TaskRequestDto.builder()
                .title("TASK-1")
                .description("Some description")
                .deadline(LocalDateTime.now().plusDays(7))
                .reviewDeadline(LocalDateTime.now().plusDays(14))
                .maxScore(100)
                .build();
    }
}
