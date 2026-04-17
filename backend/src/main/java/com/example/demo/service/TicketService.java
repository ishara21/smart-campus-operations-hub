package com.example.demo.service;



import com.example.demo.dto.TicketDTO;
import com.example.demo.entity.Ticket;
import com.example.demo.entity.User;
import com.example.demo.entity.Resource;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final NotificationService notificationService;
    
    @Transactional(readOnly = true)
    public List<TicketDTO> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TicketDTO> getUserTickets(Long userId) {
        return ticketRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TicketDTO getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return convertToDTO(ticket);
    }
    
    @Transactional
    public TicketDTO createTicket(TicketDTO ticketDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Ticket.TicketBuilder ticketBuilder = Ticket.builder()
                .user(user)
                .title(ticketDTO.getTitle())
                .category(ticketDTO.getCategory())
                .description(ticketDTO.getDescription())
                .priority(ticketDTO.getPriority())
                .status(Ticket.TicketStatus.OPEN)
                .imageUrls(ticketDTO.getImageUrls());
        
        if (ticketDTO.getResourceId() != null) {
            Resource resource = resourceRepository.findById(ticketDTO.getResourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
            ticketBuilder.resource(resource);
        }
        
        Ticket ticket = ticketBuilder.build();
        Ticket savedTicket = ticketRepository.save(ticket);
        
        return convertToDTO(savedTicket);
    }
    
    @Transactional
    public TicketDTO assignTicket(Long ticketId, Long technicianId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        
        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));
        
        ticket.setAssignedTo(technician);
        ticket.setAssignedAt(LocalDateTime.now());
        ticket.setStatus(Ticket.TicketStatus.IN_PROGRESS);
        
        Ticket updatedTicket = ticketRepository.save(ticket);
        
        // Send notification
        notificationService.createTicketAssignedNotification(updatedTicket);
        
        return convertToDTO(updatedTicket);
    }
    
    @Transactional
    public TicketDTO updateTicketStatus(Long ticketId, Ticket.TicketStatus status, String resolutionNotes) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        
        ticket.setStatus(status);
        
        if (status == Ticket.TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
            ticket.setResolutionNotes(resolutionNotes);
        } else if (status == Ticket.TicketStatus.CLOSED) {
            ticket.setClosedAt(LocalDateTime.now());
        }
        
        Ticket updatedTicket = ticketRepository.save(ticket);
        
        // Send notification
        notificationService.createTicketUpdatedNotification(updatedTicket);
        
        return convertToDTO(updatedTicket);
    }
    
    private TicketDTO convertToDTO(Ticket ticket) {
        return TicketDTO.builder()
                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .userId(ticket.getUser().getId())
                .userName(ticket.getUser().getName())
                .resourceId(ticket.getResource() != null ? ticket.getResource().getId() : null)
                .resourceName(ticket.getResource() != null ? ticket.getResource().getName() : null)
                .title(ticket.getTitle())
                .category(ticket.getCategory())
                .description(ticket.getDescription())
                .priority(ticket.getPriority())
                .status(ticket.getStatus())
                .imageUrls(ticket.getImageUrls())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null)
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getName() : null)
                .assignedAt(ticket.getAssignedAt())
                .resolutionNotes(ticket.getResolutionNotes())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
}
