package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.enums.SubmissionStatus;
import com.technokratos.agona.events.model.ResubmittedEvent;
import com.technokratos.agona.events.push.ResubmittedEventProducerService;
import com.technokratos.agona.exception.*;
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
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmitService {

    private final SubmissionFileRepository submissionFileRepository;
    private final TaskDeadlineRepository taskDeadlineRepository;
    private final SubmissionRepository submissionRepository;
    private final FileService fileService;
    private final ResubmittedEventProducerService resubmittedEventProducerService;

    @Transactional
    public SubmissionResponse submitHomework(UUID taskId, UUID studentId, List<MultipartFile> files) {
        TaskDeadline task = taskDeadlineRepository.findByTaskId(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        if (task.isDeleted()) {
            throw new TaskDeletedException(taskId);
        }

        List<Submission> existingSubmissions = submissionRepository
                .findByStudentIdAndTaskId(studentId, taskId);
        int newVersion = (existingSubmissions != null && !existingSubmissions.isEmpty()) ? existingSubmissions.size() + 1 : 1;

        if (newVersion == 1) {
            if (LocalDateTime.now().isAfter(task.getDeadline())) {
                throw new DeadlineIsExpiredException(task.getDeadline());
            }
        } else {
            Submission previous = submissionRepository
                    .findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId)
                    .orElseThrow(() -> new SubmissionNotFoundException(studentId));
            if (previous.getStatus() != SubmissionStatus.RETURNED) {
                throw new ResubmissionNotAllowedException();
            }
            if (LocalDateTime.now().isAfter(task.getReviewDeadline())) {
                throw new DeadlineIsExpiredException(task.getReviewDeadline());
            }
        }

        Submission submission = Submission.builder()
                .studentId(studentId)
                .taskId(taskId)
                .version(newVersion)
                .status(SubmissionStatus.SUBMITTED)
                .submissionFiles(new ArrayList<>())
                .build();
        Submission savedSubmission = submissionRepository.save(submission);
        log.info("Saved submission of task: {}", taskId);

        List<SubmissionFile> submissionFiles = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                byte[] content = file.getBytes();
                String minioObjectKey = fileService.uploadBytesToMinio(content, file.getContentType());

                SubmissionFile submissionFile = SubmissionFile.builder()
                        .minioObjectKey(minioObjectKey)
                        .filePath(file.getOriginalFilename())
                        .fileSize((long) content.length)
                        .totalLines(fileService.countLines(content))
                        .fileType(fileService.detectFileType(file.getOriginalFilename()))
                        .submission(savedSubmission)
                        .build();
                submissionFiles.add(submissionFile);
            } catch (java.io.IOException e) {
                throw new MinioReadException("Failed to read uploaded file: " + e.getMessage());
            }
        }
        submissionFileRepository.saveAll(submissionFiles);
        savedSubmission.setSubmissionFiles(submissionFiles);
        log.info("Saved submission files");

        if (newVersion > 1) {
            resubmittedEventProducerService.send(new ResubmittedEvent(taskId, studentId, savedSubmission.getId()));
        }

        return SubmissionResponse.builder()
                .submissionId(savedSubmission.getId())
                .taskId(taskId)
                .studentId(studentId)
                .fileCount(submissionFiles.size())
                .build();
    }

    @Transactional
    public SubmissionResponse submitZipHomework(UUID taskId, UUID studentId, MultipartFile zipFile) {
        TaskDeadline task = taskDeadlineRepository.findByTaskId(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        if (task.isDeleted()) {
            throw new TaskDeletedException(taskId);
        }

        if (!"application/zip".equals(zipFile.getContentType())
                && !zipFile.getOriginalFilename().endsWith(".zip")) {
            log.error("File should be ZIP archive");
            throw new IllegalArgumentException("File should be ZIP archive");
        }

        List<Submission> existingSubmissions = submissionRepository
                .findByStudentIdAndTaskId(studentId, taskId);
        int newVersion = (existingSubmissions != null && !existingSubmissions.isEmpty()) ? existingSubmissions.size() + 1 : 1;

        if (newVersion == 1) {
            if (LocalDateTime.now().isAfter(task.getDeadline())) {
                throw new DeadlineIsExpiredException(task.getDeadline());
            }
        } else {
            Submission previous = submissionRepository
                    .findTopByStudentIdAndTaskIdOrderByVersionDesc(studentId, taskId)
                    .orElseThrow(() -> new SubmissionNotFoundException(studentId));
            if (previous.getStatus() != SubmissionStatus.RETURNED) {
                throw new ResubmissionNotAllowedException();
            }
            if (LocalDateTime.now().isAfter(task.getReviewDeadline())) {
                throw new DeadlineIsExpiredException(task.getReviewDeadline());
            }
        }

        Submission submission = Submission.builder()
                .studentId(studentId)
                .taskId(taskId)
                .version(newVersion)
                .status(SubmissionStatus.SUBMITTED)
                .submissionFiles(new ArrayList<>())
                .build();
        Submission savedSubmission = submissionRepository.save(submission);
        log.info("Saved submission of task: {}", taskId);

        List<SubmissionFile> submissionFiles = fileService.extractAndUploadZip(zipFile, savedSubmission);
        submissionFileRepository.saveAll(submissionFiles);
        savedSubmission.setSubmissionFiles(submissionFiles);

        if (newVersion > 1) {
            resubmittedEventProducerService.send(new ResubmittedEvent(taskId, studentId, savedSubmission.getId()));
        }

        return SubmissionResponse.builder()
                .submissionId(savedSubmission.getId())
                .taskId(taskId)
                .studentId(studentId)
                .fileCount(submissionFiles.size())
                .build();
    }

}
