package com.hamidfarmani.ticketmaster.repository;

import com.hamidfarmani.ticketmaster.model.Booking;
import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Booking findByIdWithLock(@Param("id") Long id);
    
    List<Booking> findByReservationUserId(Long userId);

    @Query("SELECT b FROM Booking b WHERE b.reservation.seat.event.id = :eventId")
    List<Booking> findBookingsByEventId(@Param("eventId") Long eventId);
}