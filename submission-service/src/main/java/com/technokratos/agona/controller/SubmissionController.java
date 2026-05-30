package com.technokratos.agona.controller;

import com.technokratos.agona.api.SubmissionApi;
import com.technokratos.agona.api.dto.FinalScoreRequest;
import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.currentuser.CurrentUser;
import com.technokratos.agona.service.SubmissionService;
import com.technokratos.agona.service.SubmitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class SubmissionController implements SubmissionApi {

    private final SubmissionService submissionService;
    private final SubmitService submitService;

    @Override
    public SubmissionResponse submit(UUID taskId, List<MultipartFile> files) {
        return submitService.submitHomework(taskId, CurrentUser.currentIdAsUuid(), files);
    }

    @Override
    public SubmissionResponse getAllFilesTask(UUID taskId) {
        return submissionService.getSubmission(taskId, CurrentUser.currentIdAsUuid());
    }

    @Override
    public List<SubmissionResponse> getAllSubmissionsOfTask(UUID taskId) {
        return submissionService.getAllSubmissionsByTask(taskId);
    }

    @Override
    public SubmissionResponse submitZip(UUID taskId, MultipartFile file) {
        return submitService.submitZipHomework(taskId, CurrentUser.currentIdAsUuid(), file);
    }

    @Override
    public int getTotalLines(UUID submissionId, String filePath) {
        return submissionService.getTotalLines(submissionId, filePath);
    }

    @Override
    public SubmissionResponse getSubmissionWithoutFiles(UUID taskId, UUID studentId) {
        return submissionService.getSubmissionWithoutFiles(taskId, studentId);
    }

    @Override
    public List<SubmissionResponse> getAllSubmissionsOfStudent(UUID studentId) {
        return submissionService.getAllSubmissionsOfStudent(studentId);
    }

    @Override
    public List<SubmissionResponse> getAllSubmissionsOfStudentMeta(UUID studentId) {
        return submissionService.getAllSubmissionsOfStudentMeta(studentId);
    }

    @Override
    public SubmissionResponse giveFinalScore(FinalScoreRequest finalScoreRequest) {
        return submissionService.giveFinalScore(finalScoreRequest);
    }

    @Override
    public SubmissionResponse getSubmissionByVersion(UUID taskId, int version, UUID studentId) {
        UUID resolvedStudentId = studentId != null ? studentId : CurrentUser.currentIdAsUuid();
        return submissionService.getSubmissionByVersion(taskId, resolvedStudentId, version);
    }
}
