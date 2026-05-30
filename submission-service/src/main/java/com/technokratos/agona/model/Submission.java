package com.technokratos.agona.model;

import com.technokratos.agona.enums.SubmissionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "submission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission extends AbstractEntity {

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(nullable = false)
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status;

    @Column(name = "final_score")
    private int finalScore;

    @OneToMany(mappedBy = "submission")
    private List<SubmissionFile> submissionFiles = new ArrayList<>();

}
