package com.example.demo.dto;



import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.Ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private Long id;
    private String ticketNumber;
    
    private Long userId;
    private String userName;
    
    private Long resourceId;
    private String resourceName;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotNull(message = "Category is required")
    private Ticket.TicketCategory category;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @NotNull(message = "Priority is required")
    private Ticket.Priority priority;
    
    private Ticket.TicketStatus status;
    private List<String> imageUrls;
    
    private Long assignedToId;
    private String assignedToName;
    private LocalDateTime assignedAt;
    
    private String resolutionNotes;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
