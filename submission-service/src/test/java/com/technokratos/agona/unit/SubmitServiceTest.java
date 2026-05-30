package com.technokratos.agona.unit;

import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.enums.FileType;
import com.technokratos.agona.enums.SubmissionStatus;
import com.technokratos.agona.exception.DeadlineIsExpiredException;
import com.technokratos.agona.exception.ResubmissionNotAllowedException;
import com.technokratos.agona.exception.TaskNotFoundException;
import com.technokratos.agona.model.Submission;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.SubmissionFileRepository;
import com.technokratos.agona.repository.SubmissionRepository;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import com.technokratos.agona.service.FileService;
import com.technokratos.agona.service.SubmitService;
import com.technokratos.agona.events.push.ResubmittedEventProducerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmitServiceTest {

    @Mock
    private SubmissionFileRepository submissionFileRepository;

    @Mock
    private TaskDeadlineRepository taskDeadlineRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private FileService fileService;

    @Mock
    private ResubmittedEventProducerService resubmittedEventProducerService;

    @InjectMocks
    private SubmitService submitService;

    @Test
    void shouldCreateFirstSubmissionSuccessfully() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        TaskDeadline task = buildTask(taskId, LocalDateTime.now().plusDays(7), LocalDateTime.now().plusDays(14));
        Submission saved = buildSubmission(UUID.randomUUID(), studentId, taskId, 1, SubmissionStatus.SUBMITTED);
        MultipartFile file = new MockMultipartFile("Solution.java", "Solution.java", "text/plain", "class Solution {}".getBytes());

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.of(task));
        when(submissionRepository.findByStudentIdAndTaskId(studentId, taskId)).thenReturn(List.of());
        when(submissionRepository.save(any())).thenReturn(saved);
        when(fileService.uploadBytesToMinio(any(), any())).thenReturn("minio-key");
        when(fileService.countLines(any())).thenReturn(5);
        when(fileService.detectFileType(any())).thenReturn(FileType.JAVA);

        SubmissionResponse result = submitService.submitHomework(taskId, studentId, List.of(file));

        assertThat(result.taskId()).isEqualTo(taskId);
        assertThat(result.studentId()).isEqualTo(studentId);
        assertThat(result.fileCount()).isEqualTo(1);
    }

    @Test
    void shouldThrowTaskNotFoundWhenTaskDeadlineDoesNotExist() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submitService.submitHomework(taskId, studentId, List.of()))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void shouldThrowDeadlineExpiredOnFirstSubmission() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        TaskDeadline task = buildTask(taskId, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7));

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.of(task));
        when(submissionRepository.findByStudentIdAndTaskId(studentId, taskId)).thenReturn(List.of());

        assertThatThrownBy(() -> submitService.submitHomework(taskId, studentId, List.of()))
                .isInstanceOf(DeadlineIsExpiredException.class);
    }

    @Test
    void shouldThrowResubmissionNotAllowedWhenPreviousNotReturned() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        TaskDeadline task = buildTask(taskId, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(7));
        Submission previous = buildSubmission(UUID.randomUUID(), studentId, taskId, 1, SubmissionStatus.SUBMITTED);

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.of(task));
        when(submissionRepository.findByStudentIdAndTaskId(studentId, taskId)).thenReturn(List.of(previous));
        when(submissionRepository.findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId))
                .thenReturn(Optional.of(previous));

        assertThatThrownBy(() -> submitService.submitHomework(taskId, studentId, List.of()))
                .isInstanceOf(ResubmissionNotAllowedException.class);
    }

    private TaskDeadline buildTask(UUID taskId, LocalDateTime deadline, LocalDateTime reviewDeadline) {
        TaskDeadline task = new TaskDeadline();
        task.setTaskId(taskId);
        task.setDeadline(deadline);
        task.setReviewDeadline(reviewDeadline);
        task.setMaxScore(100);
        return task;
    }

    private Submission buildSubmission(UUID id, UUID studentId, UUID taskId, int version, SubmissionStatus status) {
        return Submission.builder()
                .studentId(studentId)
                .taskId(taskId)
                .version(version)
                .status(status)
                .build();
    }
}
