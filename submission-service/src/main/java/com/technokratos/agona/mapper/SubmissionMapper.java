package com.technokratos.agona.mapper;

import com.technokratos.agona.api.dto.SubmissionResponse;
import com.technokratos.agona.events.model.SubmissionInfo;
import com.technokratos.agona.model.Submission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SubmissionMapper {

    @Mapping(source = "id", target = "submissionId")
    @Mapping(source = "studentId", target = "userId")
    SubmissionInfo toSubmissionInfo(Submission submission);

    List<SubmissionInfo> toSubmissionInfo(List<Submission> submissions);

    @Mapping(source = "id", target = "submissionId")
    @Mapping(target = "fileCount", expression = "java(submission.getSubmissionFiles().size())")
    @Mapping(target = "files", ignore = true)
    SubmissionResponse toSubmissionResponse(Submission submission);

    List<SubmissionResponse> toSubmissionResponseList(List<Submission> submissions);

}
