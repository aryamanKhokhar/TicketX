package com.hamidfarmani.ticketmaster.controller;

import com.hamidfarmani.ticketmaster.dto.ReservationDTO;
import com.hamidfarmani.ticketmaster.model.User;
import com.hamidfarmani.ticketmaster.service.ReservationService;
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
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    
    private final ReservationService reservationService;

    @PostMapping("/seats/{seatId}")
    public ResponseEntity<ReservationDTO> reserveSeat(
            @PathVariable Long seatId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ReservationDTO.fromEntity(reservationService.reserveSeat(seatId, user)));
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long reservationId) {
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user")
    public ResponseEntity<List<ReservationDTO>> getUserReservations(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(reservationService.getUserReservations(user.getId()).stream()
            .map(ReservationDTO::fromEntity)
            .collect(Collectors.toList()));
    }
} 