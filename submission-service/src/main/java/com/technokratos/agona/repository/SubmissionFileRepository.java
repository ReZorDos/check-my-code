package com.technokratos.agona.repository;

import com.technokratos.agona.model.SubmissionFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubmissionFileRepository extends JpaRepository<SubmissionFile, UUID> {

    int countBySubmission_Id(UUID submissionId);
}
