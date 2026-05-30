package com.technokratos.agona.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "task_deadline")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDeadline extends AbstractEntity {

    @Column(name = "task_id", nullable = false, unique = true)
    private UUID taskId;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @Column(name = "review_deadline")
    private LocalDateTime reviewDeadline;

    @Column(name = "max_score")
    private Integer maxScore;

    @Column(nullable = false)
    private boolean deleted;
}
