package com.technokratos.agona.model;

import com.technokratos.agona.enums.AssignmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "review_assignment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewAssignment extends AbstractEntity {

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "reviewer_id", nullable = false)
    private UUID reviewerId;

    @Column(name = "submission_id", nullable = false)
    private UUID submissionId;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Enumerated(value = EnumType.STRING)
    private AssignmentStatus status;

    @Column(name = "round")
    private int round;

    @OneToMany(mappedBy = "reviewAssignment")
    private Set<ReviewComment> reviewComments;

}
