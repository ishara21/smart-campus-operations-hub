package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.Notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private Long userId;
    private String title;
    private String message;
    private Notification.NotificationType type;
    private Long referenceId;
    private Boolean read;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
}