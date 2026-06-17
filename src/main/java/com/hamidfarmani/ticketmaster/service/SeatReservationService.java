package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.exception.BookingException;
import com.hamidfarmani.ticketmaster.model.Reservation;
import com.hamidfarmani.ticketmaster.model.Seat;
import com.hamidfarmani.ticketmaster.model.User;
import com.hamidfarmani.ticketmaster.repository.ReservationRepository;
import com.hamidfarmani.ticketmaster.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SeatReservationService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SeatRepository seatRepository;
    private final ReservationRepository reservationRepository;
    
    private static final String RESERVATION_KEY_PREFIX = "seat:reservation:";
    private static final long RESERVATION_TIMEOUT_MINUTES = 5;

    @Transactional
    public Reservation reserveSeat(Long seatId, User user) {
        // Check if seat exists and is available
        Seat seat = seatRepository.findByIdWithLock(seatId)
            .orElseThrow(() -> new BookingException("Seat not found"));

        // Check if seat is already reserved in Redis
        String redisKey = RESERVATION_KEY_PREFIX + seatId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            throw new BookingException("Seat is already reserved");
        }

        // Check if seat is already booked
        if (reservationRepository.existsBySeatIdAndExpirationTimeAfter(seatId, LocalDateTime.now())) {
            throw new BookingException("Seat is already booked");
        }

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setSeat(seat);
        reservation.setUser(user);
        reservation.setReservationTime(LocalDateTime.now());
        reservation.setExpirationTime(LocalDateTime.now().plus(RESERVATION_TIMEOUT_MINUTES, ChronoUnit.MINUTES));

        // Save reservation to database
        reservation = reservationRepository.save(reservation);

        // Store reservation in Redis with timeout
        redisTemplate.opsForValue().set(redisKey, reservation, RESERVATION_TIMEOUT_MINUTES, TimeUnit.MINUTES);

        return reservation;
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new BookingException("Reservation not found"));

        // Remove from Redis
        String redisKey = RESERVATION_KEY_PREFIX + reservation.getSeat().getId();
        redisTemplate.delete(redisKey);

        // Delete from database
        reservationRepository.delete(reservation);
    }



    public Reservation getReservation(Long seatId) {
        String redisKey = RESERVATION_KEY_PREFIX + seatId;
        return (Reservation) redisTemplate.opsForValue().get(redisKey);
    }
} 