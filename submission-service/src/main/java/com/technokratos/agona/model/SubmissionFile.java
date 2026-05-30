package com.technokratos.agona.model;

import com.technokratos.agona.enums.FileType;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "submission_file")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionFile extends AbstractEntity {

    @Column(name = "minio_object_key")
    private String minioObjectKey;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "total_lines")
    private Integer totalLines;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_type")
    private FileType fileType;

    @ManyToOne
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

}
