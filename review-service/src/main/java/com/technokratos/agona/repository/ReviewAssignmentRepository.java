package com.technokratos.agona.repository;

import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.model.ReviewAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewAssignmentRepository extends JpaRepository<ReviewAssignment, UUID> {
    List<ReviewAssignment> findByTaskIdAndAuthorIdAndRound(UUID taskId, UUID authorId, int round);
    List<ReviewAssignment> findByTaskIdAndAuthorId(UUID taskId, UUID authorId);
    List<ReviewAssignment> findByReviewerId(UUID reviewerId);
    List<ReviewAssignment> findByReviewerIdAndStatus(UUID reviewerId, AssignmentStatus status);
    List<ReviewAssignment> findByAuthorId(UUID authorId);

    @Query("SELECT MAX(ra.round) FROM ReviewAssignment ra WHERE ra.taskId = :taskId AND ra.authorId = :authorId")
    Optional<Integer> findMaxRoundByTaskIdAndAuthorId(@Param("taskId") UUID taskId, @Param("authorId") UUID authorId);
}
