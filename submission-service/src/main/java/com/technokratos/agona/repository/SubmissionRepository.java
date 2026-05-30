package com.technokratos.agona.repository;

import com.technokratos.agona.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    Optional<Submission> findByStudentId(UUID studentId);

    List<Submission> findByStudentIdAndTaskId(UUID studentId, UUID taskId);

    Optional<Submission> findTopByStudentIdAndTaskIdOrderByVersionDesc(UUID studentId, UUID taskId);

    List<Submission> findByTaskId(UUID taskId);

    @Query("""
        select distinct s
        from Submission s
        left join fetch s.submissionFiles
        where s.taskId = :taskId
        and s.version = (
            select max(s2.version)
            from Submission s2
            where s2.studentId = s.studentId and s2.taskId = s.taskId
        )
        """)
    List<Submission> findLatestSubmissionsByTaskWithFiles(@Param("taskId") UUID taskId);

    @Query("select s from Submission s left join fetch s.submissionFiles where s.taskId = :taskId")
    List<Submission> findByTaskIdWithFiles(@Param("taskId") UUID taskId);

    @Query("select s from Submission s left join fetch s.submissionFiles where s.id = :id")
    Optional<Submission> findByIdWithFiles(@Param("id") UUID id);

    Optional<Submission> findByTaskIdAndStudentId(UUID taskId, UUID studentId);

    @Query("""
        select distinct s from Submission s
        left join fetch s.submissionFiles
        where s.studentId = :studentId
        and s.version = (
            select max(s2.version)
            from Submission s2
            where s2.studentId = s.studentId and s2.taskId = s.taskId
        )
        """)
    List<Submission> findLatestSubmissionsByStudent(@Param("studentId") UUID studentId);

    @Query("""
        select s from Submission s
        where s.taskId = :taskId
        and s.version = (
            select max(s2.version)
            from Submission s2
            where s2.studentId = s.studentId and s2.taskId = s.taskId
        )
        """)
    List<Submission> findLatestSubmissionsByTaskId(@Param("taskId") UUID taskId);

    @Query("select s from Submission s left join fetch s.submissionFiles where s.studentId = :studentId and s.taskId = :taskId and s.version = :version")
    Optional<Submission> findByStudentIdAndTaskIdAndVersionWithFiles(
            @Param("studentId") UUID studentId,
            @Param("taskId") UUID taskId,
            @Param("version") int version
    );
}
