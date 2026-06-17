package com.hamidfarmani.ticketmaster.repository;

import com.hamidfarmani.ticketmaster.model.Seat;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByEventId(Long eventId);
    

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Optional<Seat> findByIdWithLock(@Param("id") Long id);


    List<Seat> findByEventIdAndCategoryAndAvailableTrue(Long event_id, Seat.SeatCategory category);

    @Query("SELECT s FROM Seat s WHERE s.event.id = :eventId AND s.available = true AND s.reservation IS NULL")
    List<Seat> findAvailableSeatsForEvent(@Param("eventId") Long eventId);
} 