package com.technokratos.agona.client;

import com.technokratos.agona.api.dto.SubmissionMetaDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "submission-service")
public interface SubmissionServiceClient {

    @GetMapping("/api/v1/submission/student/{studentId}/meta")
    List<SubmissionMetaDto> getSubmissionsMetaByStudent(@PathVariable("studentId") UUID studentId);

}
