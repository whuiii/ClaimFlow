package com.claims.service.notification;

import com.claims.service.claim.dto.PageResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/my")
    public PageResponse<NotificationResponse>
            getMyNotifications(

                @RequestParam(defaultValue = "0")
                int page,

                @RequestParam(defaultValue = "20")
                int size) {

        Pageable pageable = PageRequest.of(

            Math.max(page, 0),

            Math.min(Math.max(size, 1), 100),

            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
            )
        );

        return notificationService
            .getMyNotifications(pageable);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {

        return Map.of(
            "unreadCount",
            notificationService.getUnreadCount()
        );
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(

            @PathVariable UUID id) {

        return notificationService.markAsRead(id);
    }
}