package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.model.Reservation;
import com.hamidfarmani.ticketmaster.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationCleanupService {

    private final ReservationRepository reservationRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String RESERVATION_KEY_PREFIX = "seat:reservation:";

    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void cleanupExpiredReservations() {
        // Find all expired reservations that don't have associated bookings
        List<Reservation> expiredReservations = reservationRepository.findExpiredReservationsWithoutBookings(LocalDateTime.now());

        // Remove expired reservations from Redis and database
        for (Reservation reservation : expiredReservations) {
            String redisKey = RESERVATION_KEY_PREFIX + reservation.getSeat().getId();
            redisTemplate.delete(redisKey);
            reservationRepository.delete(reservation);
        }
    }
} 