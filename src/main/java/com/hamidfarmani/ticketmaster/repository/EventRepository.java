package com.hamidfarmani.ticketmaster.repository;

import com.hamidfarmani.ticketmaster.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    Page<Event> findByEventDateTimeAfter(LocalDateTime now, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.eventDateTime BETWEEN :start AND :end")
    List<Event> findEventsByDateRange(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT e FROM Event e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Event> searchEvents(String searchTerm, Pageable pageable);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Event findByIdWithLock(@Param("id") Long id);

    List<Event> findByEventDateTimeGreaterThanOrderByEventDateTimeAsc(LocalDateTime now);
} 