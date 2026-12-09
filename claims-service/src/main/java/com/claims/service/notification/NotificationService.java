package com.claims.service.notification;

import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.dto.PageResponse;
import com.claims.service.user.User;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class NotificationService {

    private final NotificationRepository notificationRepository;

    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse>
            getMyNotifications(Pageable pageable) {

        User user = currentUserService.getCurrentUser();

        return PageResponse.from(

            notificationRepository
                .findByRecipientId(
                    user.getId(),
                    pageable
                )
                .map(NotificationResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {

        User user = currentUserService.getCurrentUser();

        return notificationRepository
            .countByRecipientIdAndReadFlagFalse(
                user.getId()
            );
    }

    @Transactional
    public NotificationResponse markAsRead(UUID id) {

        User user = currentUserService.getCurrentUser();

        Notification notification =
            notificationRepository
                .findByIdAndRecipientId(
                    id,
                    user.getId()
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                    )
                );

        notification.setReadFlag(true);

        return NotificationResponse.from(
            notificationRepository.save(notification)
        );
    }
}