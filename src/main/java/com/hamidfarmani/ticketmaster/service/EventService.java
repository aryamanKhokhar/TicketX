package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.model.Event;
import com.hamidfarmani.ticketmaster.model.Seat;
import com.hamidfarmani.ticketmaster.repository.EventRepository;
import com.hamidfarmani.ticketmaster.repository.SeatRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.StaleObjectStateException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventService {
    
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public Event createEvent(Event event) {
        // Validate event capacity
        if (event.getTotalCapacity() <= 0) {
            throw new IllegalArgumentException("Event capacity must be greater than 0");
        }

        // Create seats for the event
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= event.getTotalCapacity(); i++) {
            Seat seat = new Seat();
            seat.setEvent(event);
            seat.setSeatNumber(String.format("%03d", i));
            seat.setCategory(Seat.SeatCategory.GENERAL); // Default category
            seat.setPrice(event.getPrice()); // Default price
            seat.setAvailable(true);
            seats.add(seat);
        }
        event.setSeats(seats);
        
        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public Event getEvent(Long eventId) {
        return eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    @Transactional(readOnly = true)
    public List<Event> getUpcomingEvents() {
        return eventRepository.findByEventDateTimeGreaterThanOrderByEventDateTimeAsc(LocalDateTime.now());
    }

    @Transactional
    public Event updateEvent(Long eventId, Event updatedEvent) {
        Event event = getEvent(eventId);
        
        // Update event details
        event.setName(updatedEvent.getName());
        event.setDescription(updatedEvent.getDescription());
        event.setEventDateTime(updatedEvent.getEventDateTime());
        event.setVenue(updatedEvent.getVenue());
        
        try {
            return eventRepository.save(event);
        } catch (StaleObjectStateException e) {
            throw new RuntimeException("Event was modified by another user. Please try again.");
        }
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        Event event = getEvent(eventId);
        eventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public List<Seat> getAvailableSeats(Long eventId) {
        return seatRepository.findAvailableSeatsForEvent(eventId);
    }

    @Transactional(readOnly = true)
    public List<Seat> getAvailableSeatsByCategory(Long eventId, Seat.SeatCategory category) {
      return seatRepository.findByEventIdAndCategoryAndAvailableTrue(
            eventId, category);
    }
} 