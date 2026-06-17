package com.hamidfarmani.ticketmaster.dto;

import com.hamidfarmani.ticketmaster.model.Seat;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SeatDTO {
    private Long id;
    private String seatNumber;
    private Seat.SeatCategory category;
    private BigDecimal price;
    private boolean available;
    private Long eventId;

    public static SeatDTO fromEntity(Seat seat) {
        SeatDTO dto = new SeatDTO();
        dto.setId(seat.getId());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setCategory(seat.getCategory());
        dto.setPrice(seat.getPrice());
        dto.setAvailable(seat.isAvailable());
        dto.setEventId(seat.getEvent().getId());
        return dto;
    }
} 