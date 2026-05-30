package com.technokratos.agona.model;

import com.technokratos.agona.enums.NotificationType;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private String id;

    @Field("user_id")
    private String userId;

    @Field("type")
    private NotificationType type;

    @Field("message")
    private String message;

    @Field("is_read")
    private boolean read;

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;
}