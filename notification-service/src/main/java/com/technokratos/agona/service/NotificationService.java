package com.technokratos.agona.service;

import com.technokratos.agona.api.dto.NotificationResponseDto;
import com.technokratos.agona.events.model.ReviewAssignmentInfo;
import com.technokratos.agona.events.model.ReviewCompletedEvent;
import com.technokratos.agona.events.model.ReviewersAssignedEvent;
import com.technokratos.agona.mapper.NotificationMapper;
import com.technokratos.agona.model.Notification;
import com.technokratos.agona.enums.NotificationType;
import com.technokratos.agona.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final NotificationMapper notificationMapper;
    private final KeycloakUserService keycloakUserService;

    public void processReviewersAssigned(ReviewersAssignedEvent event) {
        for (ReviewAssignmentInfo assignment : event.assignments()) {
            String message = String.format(
                    "Вам назначено ревью. Дедлайн: %s", event.reviewDeadline());
            saveNotification(
                    assignment.reviewerId().toString(),
                    NotificationType.REVIEW_ASSIGNED,
                    message
            );

            keycloakUserService.getUserEmail(assignment.reviewerId().toString())
                    .ifPresent(email -> sendEmail(
                            email,
                            "[CheckMyCode] Вам назначено ревью",
                            message
                    ));
        }
    }

    public void processReviewCompleted(ReviewCompletedEvent event) {
        String message = String.format(
                "Ваше решение проверено (раунд %d)", event.round());
        saveNotification(
                event.authorId().toString(),
                NotificationType.REVIEW_COMPLETED,
                message
        );

        keycloakUserService.getUserEmail(event.authorId().toString())
                .ifPresent(email -> sendEmail(
                        email,
                        "[CheckMyCode] Ваше решение проверено",
                        message
                ));
    }

    public List<NotificationResponseDto> getNotificationsForUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return notificationMapper.toDtoList(
                notificationRepository.findByUserId(userId, pageable).getContent()
        );
    }

    public List<NotificationResponseDto> getUnreadForUser(String userId) {
        return notificationMapper.toDtoList(notificationRepository.findByUserIdAndRead(userId, false));
    }

    public void markAsRead(String notificationId) {
        notificationRepository.markAsReadById(notificationId);
    }

    private void saveNotification(String userId, NotificationType type, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .type(type)
                .message(message)
                .read(false)
                .build();
        notificationRepository.save(notification);
        log.info("Saved notification [{}] for user {}", type, userId);
    }

    private void sendEmail(String to, String subject, String text) {
        if (to == null || to.isBlank()) {
            log.warn("Email address is empty, skipping email send");
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(text);
            mailSender.send(mail);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}