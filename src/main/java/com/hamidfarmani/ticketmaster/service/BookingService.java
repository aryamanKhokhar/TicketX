package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.model.Booking;
import com.hamidfarmani.ticketmaster.model.BookingStatus;
import com.hamidfarmani.ticketmaster.model.Reservation;
import com.hamidfarmani.ticketmaster.repository.BookingRepository;
import com.hamidfarmani.ticketmaster.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Transactional
    public Booking createBooking(Long reservationId) {
        // Get reservation with lock
        Reservation reservation = reservationRepository.findByIdWithLock(reservationId);
        if (reservation == null || !reservation.isActive()) {
            throw new RuntimeException("Reservation not found or already cancelled");
        }

        // Check if reservation has expired
        if (reservation.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reservation has expired");
        }

        // Create booking
        Booking booking = new Booking();
        booking.setReservation(reservation);
        booking.setTotalAmount(reservation.getSeat().getPrice());
        booking.setStatus(BookingStatus.CONFIRMED);

        // Save booking
        booking = bookingRepository.save(booking);

        // Confirm reservation (this will mark the seat as unavailable)
        reservationService.confirmReservation(reservationId);

        return booking;
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findByIdWithLock(bookingId);
        if (booking == null) {
            throw new RuntimeException("Booking not found");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Booking cannot be cancelled");
        }

        // Cancel booking
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Cancel reservation
        reservationService.cancelReservation(booking.getReservation().getId());
    }

    @Transactional(readOnly = true)
    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByReservationUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Booking> getEventBookings(Long eventId) {
        return bookingRepository.findBookingsByEventId(eventId);
    }
} 