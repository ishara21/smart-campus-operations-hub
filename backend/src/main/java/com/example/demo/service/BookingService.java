package com.example.demo.service;



import com.example.demo.dto.BookingDTO;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Resource;
import com.example.demo.entity.User;
import com.example.demo.exception.BookingConflictException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ResourceRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {
    
    private final BookingRepository bookingRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    
    @Transactional(readOnly = true)
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookingDTO> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return convertToDTO(booking);
    }
    
    @Transactional
    public BookingDTO createBooking(BookingDTO bookingDTO, Long userId) {
        // Validate time range
        if (bookingDTO.getEndTime().isBefore(bookingDTO.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        
        // Check for overlapping bookings
        if (bookingRepository.existsOverlappingBooking(
                bookingDTO.getResourceId(), 
                bookingDTO.getStartTime(), 
                bookingDTO.getEndTime())) {
            throw new BookingConflictException("Resource is already booked for the selected time");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Resource resource = resourceRepository.findById(bookingDTO.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
        
        Booking booking = Booking.builder()
                .user(user)
                .resource(resource)
                .startTime(bookingDTO.getStartTime())
                .endTime(bookingDTO.getEndTime())
                .purpose(bookingDTO.getPurpose())
                .numAttendees(bookingDTO.getNumAttendees())
                .status(Booking.BookingStatus.PENDING)
                .notes(bookingDTO.getNotes())
                .build();
        
        Booking savedBooking = bookingRepository.save(booking);
        return convertToDTO(savedBooking);
    }
    
    @Transactional
    public BookingDTO approveBooking(Long bookingId, Long approvedBy) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        
        booking.setStatus(Booking.BookingStatus.APPROVED);
        booking.setApprovedBy(approvedBy);
        booking.setApprovedAt(LocalDateTime.now());
        
        Booking updatedBooking = bookingRepository.save(booking);
        
        // Send notification
        notificationService.createBookingApprovedNotification(updatedBooking);
        
        return convertToDTO(updatedBooking);
    }
    
    @Transactional
    public BookingDTO rejectBooking(Long bookingId, String reason) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        
        booking.setStatus(Booking.BookingStatus.REJECTED);
        booking.setRejectionReason(reason);
        
        Booking updatedBooking = bookingRepository.save(booking);
        
        // Send notification
        notificationService.createBookingRejectedNotification(updatedBooking);
        
        return convertToDTO(updatedBooking);
    }
    
    @Transactional
    public BookingDTO cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only cancel your own bookings");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.save(booking);
        
        return convertToDTO(updatedBooking);
    }
    
    private BookingDTO convertToDTO(Booking booking) {
        return BookingDTO.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getName())
                .resourceId(booking.getResource().getId())
                .resourceName(booking.getResource().getName())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .purpose(booking.getPurpose())
                .numAttendees(booking.getNumAttendees())
                .status(booking.getStatus())
                .notes(booking.getNotes())
                .rejectionReason(booking.getRejectionReason())
                .approvedBy(booking.getApprovedBy())
                .approvedAt(booking.getApprovedAt())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
