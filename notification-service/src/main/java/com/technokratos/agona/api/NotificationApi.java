package com.technokratos.agona.api;

import com.technokratos.agona.api.dto.NotificationResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/notifications")
public interface NotificationApi {

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<NotificationResponseDto> getAll(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size);

    @GetMapping("/unread")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    List<NotificationResponseDto> getUnread();

    @PatchMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    ResponseEntity<Void> markAsRead(@PathVariable String id);
}
