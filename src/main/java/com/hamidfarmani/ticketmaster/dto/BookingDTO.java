package com.hamidfarmani.ticketmaster.dto;

import com.hamidfarmani.ticketmaster.model.Booking;
import com.hamidfarmani.ticketmaster.model.BookingStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
public class BookingDTO {
    private Long id;
    private Long reservationId;
    private BigDecimal totalAmount;
    private LocalDateTime bookingTime;
    private BookingStatus status;

    public static BookingDTO fromEntity(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setReservationId(booking.getReservation().getId());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setBookingTime(booking.getBookingTime());
        dto.setStatus(booking.getStatus());
        return dto;
    }
} 