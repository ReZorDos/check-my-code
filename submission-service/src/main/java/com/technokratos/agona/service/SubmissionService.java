package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.FileContentResponse;
import com.technokratos.agona.api.dto.FinalScoreRequest;
import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.enums.SubmissionStatus;
import com.technokratos.agona.exception.*;
import com.technokratos.agona.mapper.SubmissionMapper;
import com.technokratos.agona.model.Submission;
import com.technokratos.agona.model.SubmissionFile;
import com.technokratos.agona.model.TaskDeadline;
import com.technokratos.agona.repository.SubmissionFileRepository;
import com.technokratos.agona.repository.SubmissionRepository;
import com.technokratos.agona.repository.TaskDeadlineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final SubmissionFileRepository submissionFileRepository;
    private final SubmissionRepository submissionRepository;
    private final TaskDeadlineRepository taskDeadlineRepository;
    private final FileService fileService;
    private final SubmissionMapper submissionMapper;

    @Transactional(readOnly = true)
    public SubmissionResponse getSubmission(UUID taskId, UUID studentId) {
        Submission submission = submissionRepository.findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId)
                .orElseThrow(() -> new SubmissionNotFoundException(taskId, studentId));
        List<SubmissionFile> submissionFiles = submission.getSubmissionFiles();

        List<FileContentResponse> files = new ArrayList<>();
        for (SubmissionFile file : submissionFiles) {
            String content = fileService.readFileContentFromMinio(file.getMinioObjectKey());
            String fileName = fileService.extractFileNameFromPath(file.getFilePath());

            files.add(FileContentResponse.builder()
                    .fileName(fileName)
                    .filePath(file.getFilePath())
                    .lines(splitLines(content))
                    .fileSize(file.getFileSize())
                    .totalLines(file.getTotalLines())
                    .build());
        }
        log.info("Get all content from submission");

        return SubmissionResponse.builder()
                .submissionId(submission.getId())
                .studentId(studentId)
                .taskId(taskId)
                .fileCount(files.size())
                .finalScore(submission.getFinalScore())
                .files(files)
                .build();
    }

    @Transactional(readOnly = true)
    public int getTotalLines(UUID submissionId, String filePath) {
        Submission submission = submissionRepository.findByIdWithFiles(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        SubmissionFile file = submission.getSubmissionFiles().stream()
                .filter(f -> filePath.equals(f.getFilePath()))
                .findFirst()
                .orElseThrow(() -> new SubmissionFileNotFoundException(filePath, submissionId));

        return file.getTotalLines() != null ? file.getTotalLines() : 0;
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAllSubmissionsByTask(UUID taskId) {
        List<Submission> submissions = submissionRepository.findLatestSubmissionsByTaskWithFiles(taskId);
        List<SubmissionResponse> submissionsResult = new ArrayList<>();

        for (Submission submission : submissions) {
            List<FileContentResponse> files = new ArrayList<>();
            for (SubmissionFile file : submission.getSubmissionFiles()) {
                String content = fileService.readFileContentFromMinio(file.getMinioObjectKey());
                files.add(FileContentResponse.builder()
                        .fileName(fileService.extractFileNameFromPath(file.getFilePath()))
                        .filePath(file.getFilePath())
                        .lines(splitLines(content))
                        .fileSize(file.getFileSize())
                        .build());
            }

            submissionsResult.add(SubmissionResponse.builder()
                    .submissionId(submission.getId())
                    .studentId(submission.getStudentId())
                    .taskId(submission.getTaskId())
                    .fileCount(files.size())
                    .files(files)
                    .build());
        }
        return submissionsResult;
    }

    public void markAsReturned(UUID submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        submission.setStatus(SubmissionStatus.RETURNED);
        submissionRepository.save(submission);
        log.info("Submission {} marked as RETURNED", submissionId);
    }

    @Transactional
    public void markAsReviewNotAvailable(UUID taskId) {
        List<Submission> submissions = submissionRepository.findLatestSubmissionsByTaskId(taskId);
        submissions.forEach(s -> s.setStatus(SubmissionStatus.REVIEW_NOT_AVAILABLE));
        submissionRepository.saveAll(submissions);
        log.info("Marked {} submission(s) as REVIEW_NOT_AVAILABLE for taskId={}", submissions.size(), taskId);
    }

    public SubmissionResponse getSubmissionWithoutFiles(UUID taskId, UUID studentId) {
        Submission submission = submissionRepository
                .findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId)
                .orElseThrow(() -> new SubmissionNotFoundException(studentId));

        return buildMetaResponse(submission);
    }

    @Transactional(readOnly = true)
    public SubmissionResponse getSubmissionByVersion(UUID taskId, UUID studentId, int version) {
        Submission submission = submissionRepository
                .findByStudentIdAndTaskIdAndVersionWithFiles(studentId, taskId, version)
                .orElseThrow(() -> new SubmissionNotFoundException(taskId, studentId));

        List<FileContentResponse> files = new ArrayList<>();
        for (SubmissionFile file : submission.getSubmissionFiles()) {
            String content = fileService.readFileContentFromMinio(file.getMinioObjectKey());
            String fileName = fileService.extractFileNameFromPath(file.getFilePath());

            files.add(FileContentResponse.builder()
                    .fileName(fileName)
                    .filePath(file.getFilePath())
                    .lines(splitLines(content))
                    .fileSize(file.getFileSize())
                    .totalLines(file.getTotalLines())
                    .build());
        }

        log.info("Get submission version {} for student {} and task {}", version, studentId, taskId);

        return SubmissionResponse.builder()
                .submissionId(submission.getId())
                .studentId(studentId)
                .taskId(taskId)
                .fileCount(files.size())
                .finalScore(submission.getFinalScore())
                .files(files)
                .build();
    }

    public List<SubmissionResponse> getAllSubmissionsOfStudent(UUID studentId) {
        List<Submission> submissions = submissionRepository.findLatestSubmissionsByStudent(studentId);
        return submissionMapper.toSubmissionResponseList(submissions);
    }

    public List<SubmissionResponse> getAllSubmissionsOfStudentMeta(UUID studentId) {
        return submissionRepository.findLatestSubmissionsByStudent(studentId)
                .stream()
                .map(s -> SubmissionResponse.builder()
                        .submissionId(s.getId())
                        .studentId(s.getStudentId())
                        .taskId(s.getTaskId())
                        .fileCount(s.getSubmissionFiles().size())
                        .finalScore(s.getFinalScore())
                        .build())
                .toList();
    }

    public SubmissionResponse giveFinalScore(FinalScoreRequest finalScoreRequest) {
        TaskDeadline task = taskDeadlineRepository.findByTaskId(finalScoreRequest.taskId())
                .orElseThrow(() -> new TaskNotFoundException(finalScoreRequest.taskId()));

        Submission submission = submissionRepository
                .findTopByStudentIdAndTaskIdOrderByVersionDesc(
                        finalScoreRequest.studentId(),
                        finalScoreRequest.taskId()
                )
                .orElseThrow(() -> new SubmissionByStudentIdNotFoundException(finalScoreRequest.studentId()));

        if (task.getMaxScore() < finalScoreRequest.score()) {
            throw new FinalScoreMoreThanMaxScoreException(task.getMaxScore(), finalScoreRequest.score());
        }
        submission.setFinalScore(finalScoreRequest.score());
        submissionRepository.save(submission);
        log.info("Set final score {} for submission {} (task={}, student={})",
                finalScoreRequest.score(), submission.getId(),
                finalScoreRequest.taskId(), finalScoreRequest.studentId());

        return buildMetaResponse(submission);
    }

    private SubmissionResponse buildMetaResponse(Submission submission) {
        int fileCount = submissionFileRepository.countBySubmission_Id(submission.getId());
        return SubmissionResponse.builder()
                .submissionId(submission.getId())
                .studentId(submission.getStudentId())
                .taskId(submission.getTaskId())
                .fileCount(fileCount)
                .finalScore(submission.getFinalScore())
                .build();
    }

    private List<String> splitLines(String content) {
        if (content.isEmpty()) return List.of();
        return Arrays.asList(content.replace("\r\n", "\n").replace("\r", "\n").split("\n", -1));
    }
}