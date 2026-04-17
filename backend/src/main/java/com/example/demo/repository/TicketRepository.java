package com.example.demo.repository;



import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Ticket;
import com.example.demo.entity.User;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketNumber(String ticketNumber);
    List<Ticket> findByUser(User user);
    List<Ticket> findByAssignedTo(User assignedTo);
    List<Ticket> findByStatus(Ticket.TicketStatus status);
    List<Ticket> findByCategory(Ticket.TicketCategory category);
    List<Ticket> findByPriority(Ticket.Priority priority);
    
    @Query("SELECT t FROM Ticket t WHERE t.user.id = :userId ORDER BY t.createdAt DESC")
    List<Ticket> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo.id = :technicianId ORDER BY t.priority DESC, t.createdAt ASC")
    List<Ticket> findByTechnicianId(@Param("technicianId") Long technicianId);
}
