package com.technokratos.agona.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "submission-service")
public interface SubmissionServiceClient {

    @GetMapping("api/v1/submission/count/{submissionId}")
    int getTotalLines(@PathVariable("submissionId") UUID submissionId,
                      @RequestParam("filePath") String filePath);

}
