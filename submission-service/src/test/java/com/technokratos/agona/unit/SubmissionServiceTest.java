package com.technokratos.agona.unit;

import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.api.dto.FinalScoreRequest;
import com.technokratos.agona.enums.SubmissionStatus;
import com.technokratos.agona.exception.FinalScoreMoreThanMaxScoreException;
import com.technokratos.agona.exception.SubmissionNotFoundException;
import com.technokratos.agona.exception.TaskNotFoundException;
import com.technokratos.agona.mapper.SubmissionMapper;
import com.technokratos.agona.model.Submission;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.SubmissionFileRepository;
import com.technokratos.agona.repository.SubmissionRepository;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import com.technokratos.agona.service.FileService;
import com.technokratos.agona.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionFileRepository submissionFileRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private TaskDeadlineRepository taskDeadlineRepository;

    @Mock
    private FileService fileService;

    @Mock
    private SubmissionMapper submissionMapper;

    @InjectMocks
    private SubmissionService submissionService;

    @Test
    void shouldMarkSubmissionAsReturned() {
        UUID submissionId = UUID.randomUUID();
        Submission submission = buildSubmission(submissionId, SubmissionStatus.SUBMITTED);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));

        submissionService.markAsReturned(submissionId);

        assertThat(submission.getStatus()).isEqualTo(SubmissionStatus.RETURNED);
        verify(submissionRepository).save(submission);
    }

    @Test
    void shouldThrowWhenMarkingNonExistentSubmissionAsReturned() {
        UUID submissionId = UUID.randomUUID();

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.markAsReturned(submissionId))
                .isInstanceOf(SubmissionNotFoundException.class);
    }

    @Test
    void shouldGiveFinalScore() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        TaskDeadline task = buildTask(taskId, 100);
        Submission submission = buildSubmission(UUID.randomUUID(), SubmissionStatus.SUBMITTED);
        submission.setStudentId(studentId);
        submission.setTaskId(taskId);
        FinalScoreRequest request = new FinalScoreRequest(taskId, studentId, 85);

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.of(task));
        when(submissionRepository.findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId))
                .thenReturn(Optional.of(submission));
        when(submissionRepository.save(submission)).thenReturn(submission);
        when(submissionFileRepository.countBySubmission_Id(submission.getId())).thenReturn(2);

        SubmissionResponse result = submissionService.giveFinalScore(request);

        assertThat(submission.getFinalScore()).isEqualTo(85);
        assertThat(result.finalScore()).isEqualTo(85);
    }

    @Test
    void shouldThrowWhenScoreExceedsMaxScore() {
        UUID taskId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        TaskDeadline task = buildTask(taskId, 100);
        Submission submission = buildSubmission(UUID.randomUUID(), SubmissionStatus.SUBMITTED);
        FinalScoreRequest request = new FinalScoreRequest(taskId, studentId, 150);

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.of(task));
        when(submissionRepository.findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId))
                .thenReturn(Optional.of(submission));

        assertThatThrownBy(() -> submissionService.giveFinalScore(request))
                .isInstanceOf(FinalScoreMoreThanMaxScoreException.class);
    }

    @Test
    void shouldThrowTaskNotFoundWhenGivingFinalScore() {
        UUID taskId = UUID.randomUUID();
        FinalScoreRequest request = new FinalScoreRequest(taskId, UUID.randomUUID(), 50);

        when(taskDeadlineRepository.findByTaskId(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> submissionService.giveFinalScore(request))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void shouldReturnAllSubmissionsOfStudent() {
        UUID studentId = UUID.randomUUID();
        List<Submission> submissions = List.of(buildSubmission(UUID.randomUUID(), SubmissionStatus.SUBMITTED));
        List<SubmissionResponse> expected = List.of(buildResponse(UUID.randomUUID(), studentId));

        when(submissionRepository.findLatestSubmissionsByStudent(studentId)).thenReturn(submissions);
        when(submissionMapper.toSubmissionResponseList(submissions)).thenReturn(expected);

        List<SubmissionResponse> result = submissionService.getAllSubmissionsOfStudent(studentId);

        assertThat(result).hasSize(1);
    }

    private Submission buildSubmission(UUID id, SubmissionStatus status) {
        Submission s = new Submission();
        s.setStatus(status);
        return s;
    }

    private TaskDeadline buildTask(UUID taskId, int maxScore) {
        TaskDeadline t = new TaskDeadline();
        t.setTaskId(taskId);
        t.setMaxScore(maxScore);
        return t;
    }

    private SubmissionResponse buildResponse(UUID submissionId, UUID studentId) {
        return SubmissionResponse.builder()
                .submissionId(submissionId)
                .studentId(studentId)
                .taskId(UUID.randomUUID())
                .fileCount(0)
                .build();
    }
}
