package com.example.demo.repository;



import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Resource;
import com.example.demo.entity.User;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);
    List<Booking> findByResource(Resource resource);
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.createdAt DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE " +
           "b.resource.id = :resourceId AND " +
           "b.status IN ('PENDING', 'APPROVED') AND " +
           "((b.startTime < :endTime AND b.endTime > :startTime))")
    boolean existsOverlappingBooking(
        @Param("resourceId") Long resourceId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT b FROM Booking b WHERE " +
           "b.resource.id = :resourceId AND " +
           "b.id != :bookingId AND " +
           "b.status IN ('PENDING', 'APPROVED') AND " +
           "((b.startTime < :endTime AND b.endTime > :startTime))")
    List<Booking> findOverlappingBookings(
        @Param("resourceId") Long resourceId,
        @Param("bookingId") Long bookingId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
