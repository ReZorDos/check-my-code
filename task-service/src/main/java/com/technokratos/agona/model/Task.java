package com.technokratos.agona.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Task extends AbstractEntity {

    private String title;
    private String description;
    private String starterCode;
    private LocalDateTime deadline;
    private LocalDateTime reviewDeadline;
    private Integer maxScore;
    private boolean processed;
    private boolean deleted;

}
