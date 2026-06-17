package com.hamidfarmani.ticketmaster.dto;

import com.hamidfarmani.ticketmaster.model.Reservation;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReservationDTO {
    private Long id;
    private Long seatId;
    private Long userId;
    private LocalDateTime reservationTime;
    private LocalDateTime expirationTime;
    private boolean isActive;

    public static ReservationDTO fromEntity(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(reservation.getId());
        dto.setSeatId(reservation.getSeat().getId());
        dto.setUserId(reservation.getUser().getId());
        dto.setReservationTime(reservation.getReservationTime());
        dto.setExpirationTime(reservation.getExpirationTime());
        dto.setActive(reservation.isActive());
        return dto;
    }
} 