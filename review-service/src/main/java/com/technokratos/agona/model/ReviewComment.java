package com.technokratos.agona.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Entity
@Table(name = "review_comment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewComment extends AbstractEntity {

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "start_line")
    private int startLine;

    @Column(name = "end_line")
    private int endLine;

    @Column(nullable = false)
    private String content;

    @Column(name = "round", nullable = false)
    private int round;

    @ManyToOne
    @JoinColumn(name = "review_assignment_id", nullable = false)
    private ReviewAssignment reviewAssignment;

    @ManyToOne
    @JoinColumn(name = "parent_comment_id")
    private ReviewComment parentComment;

    @OneToMany(mappedBy = "parentComment")
    private List<ReviewComment> replies;

}
