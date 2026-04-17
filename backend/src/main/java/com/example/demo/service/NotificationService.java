package com.example.demo.service;



import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.NotificationDTO;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Notification;
import com.example.demo.entity.Ticket;
import com.example.demo.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Transactional(readOnly = true)
    public List<NotificationDTO> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }
    
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        });
    }
    
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }
    
    @Transactional
    public void createBookingApprovedNotification(Booking booking) {
        Notification notification = Notification.builder()
                .user(booking.getUser())
                .title("Booking Approved")
                .message(String.format("Your booking for %s has been approved", booking.getResource().getName()))
                .type(Notification.NotificationType.BOOKING_APPROVED)
                .referenceId(booking.getId())
                .build();
        
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createBookingRejectedNotification(Booking booking) {
        Notification notification = Notification.builder()
                .user(booking.getUser())
                .title("Booking Rejected")
                .message(String.format("Your booking for %s has been rejected", booking.getResource().getName()))
                .type(Notification.NotificationType.BOOKING_REJECTED)
                .referenceId(booking.getId())
                .build();
        
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void createTicketAssignedNotification(Ticket ticket) {
        if (ticket.getAssignedTo() != null) {
            Notification notification = Notification.builder()
                    .user(ticket.getAssignedTo())
                    .title("Ticket Assigned")
                    .message(String.format("Ticket %s has been assigned to you", ticket.getTicketNumber()))
                    .type(Notification.NotificationType.TICKET_ASSIGNED)
                    .referenceId(ticket.getId())
                    .build();
            
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void createTicketUpdatedNotification(Ticket ticket) {
        Notification notification = Notification.builder()
                .user(ticket.getUser())
                .title("Ticket Updated")
                .message(String.format("Your ticket %s has been updated to %s", 
                        ticket.getTicketNumber(), ticket.getStatus()))
                .type(Notification.NotificationType.TICKET_UPDATED)
                .referenceId(ticket.getId())
                .build();
        
        notificationRepository.save(notification);
    }
    
    private NotificationDTO convertToDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .userId(notification.getUser().getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .referenceId(notification.getReferenceId())
                .read(notification.getRead())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
