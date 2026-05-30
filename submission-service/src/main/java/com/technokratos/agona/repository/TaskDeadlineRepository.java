package com.technokratos.agona.repository;

import com.technokratos.agona.model.TaskDeadline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskDeadlineRepository extends JpaRepository<TaskDeadline, UUID> {
    Optional<TaskDeadline> findByTaskId(UUID taskId);
}
