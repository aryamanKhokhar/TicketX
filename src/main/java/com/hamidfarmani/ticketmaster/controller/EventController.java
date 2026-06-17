package com.hamidfarmani.ticketmaster.controller;

import com.hamidfarmani.ticketmaster.dto.EventDTO;
import com.hamidfarmani.ticketmaster.dto.SeatDTO;
import com.hamidfarmani.ticketmaster.model.Event;
import com.hamidfarmani.ticketmaster.model.Seat;
import com.hamidfarmani.ticketmaster.service.EventService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@RequestBody Event event) {
        return ResponseEntity.ok(EventDTO.fromEntity(eventService.createEvent(event)));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventDTO> getEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(EventDTO.fromEntity(eventService.getEvent(eventId)));
    }

    @GetMapping
    public ResponseEntity<List<EventDTO>> getUpcomingEvents() {
        return ResponseEntity.ok(eventService.getUpcomingEvents().stream()
            .map(EventDTO::fromEntity)
            .collect(Collectors.toList()));
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long eventId, @RequestBody Event event) {
        return ResponseEntity.ok(EventDTO.fromEntity(eventService.updateEvent(eventId, event)));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{eventId}/seats")
    public ResponseEntity<List<SeatDTO>> getAvailableSeats(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getAvailableSeats(eventId).stream()
            .map(SeatDTO::fromEntity)
            .collect(Collectors.toList()));
    }

    @GetMapping("/{eventId}/seats/category/{category}")
    public ResponseEntity<List<SeatDTO>> getAvailableSeatsByCategory(
            @PathVariable Long eventId,
            @PathVariable Seat.SeatCategory category) {
        return ResponseEntity.ok(eventService.getAvailableSeatsByCategory(eventId, category).stream()
            .map(SeatDTO::fromEntity)
            .collect(Collectors.toList()));
    }
} 