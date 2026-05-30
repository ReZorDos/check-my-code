package com.technokratos.agona.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OutboxTaskEvent extends AbstractEntity {

    private UUID taskId;
    private LocalDateTime deadline;
    private LocalDateTime reviewDeadline;
    private Integer maxScore;
    private boolean sent;

}
