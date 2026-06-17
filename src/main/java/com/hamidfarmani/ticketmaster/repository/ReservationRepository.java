package com.hamidfarmani.ticketmaster.repository;

import com.hamidfarmani.ticketmaster.model.Reservation;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByExpirationTimeBefore(LocalDateTime now);

    boolean existsBySeatIdAndExpirationTimeAfter(Long seatId, LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Reservation findByIdWithLock(@Param("id") Long id);

    @Query("SELECT r FROM Reservation r WHERE r.expirationTime < :now AND r.isActive = true")
    List<Reservation> findExpiredReservations(@Param("now") LocalDateTime now);

    List<Reservation> findByUserIdAndIsActiveTrue(Long userId);

    @Query("SELECT r FROM Reservation r WHERE r.seat.id = :seatId AND r.isActive = true")
    Reservation findActiveReservationForSeat(@Param("seatId") Long seatId);

    @Query("SELECT r FROM Reservation r WHERE r.expirationTime < :now AND r.isActive = true AND NOT EXISTS (SELECT 1 FROM Booking b WHERE b.reservation = r)")
    List<Reservation> findExpiredReservationsWithoutBookings(@Param("now") LocalDateTime now);
} 