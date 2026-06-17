package com.hamidfarmani.ticketmaster.controller;

import com.hamidfarmani.ticketmaster.dto.BookingDTO;
import com.hamidfarmani.ticketmaster.model.User;
import com.hamidfarmani.ticketmaster.service.BookingService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reservations/{reservationId}")
    public ResponseEntity<BookingDTO> createBooking(
            @PathVariable Long reservationId) {
        return ResponseEntity.ok(BookingDTO.fromEntity(bookingService.createBooking(reservationId)));
    }

    @GetMapping("/user")
    public ResponseEntity<List<BookingDTO>> getUserBookings(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(bookingService.getUserBookings(user.getId()).stream()
            .map(BookingDTO::fromEntity)
            .collect(Collectors.toList()));
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<BookingDTO>> getEventBookings(
            @PathVariable Long eventId) {
        return ResponseEntity.ok(bookingService.getEventBookings(eventId).stream()
            .map(BookingDTO::fromEntity)
            .collect(Collectors.toList()));
    }
} 