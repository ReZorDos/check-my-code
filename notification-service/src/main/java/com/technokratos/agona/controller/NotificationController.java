package com.technokratos.agona.controller;

import com.technokratos.agona.api.NotificationApi;
import com.technokratos.agona.api.dto.NotificationResponseDto;
import com.technokratos.agona.currentuser.CurrentUser;
import com.technokratos.agona.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController implements NotificationApi {

    private final NotificationService notificationService;

    @Override
    public List<NotificationResponseDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return notificationService.getNotificationsForUser(CurrentUser.currentId(), page, size);
    }

    @Override
    public List<NotificationResponseDto> getUnread() {
        return notificationService.getUnreadForUser(CurrentUser.currentId());
    }

    @Override
    public ResponseEntity<Void> markAsRead(String id) {
        notificationService.markAsRead(id);
        return ResponseEntity.noContent().build();
    }
}