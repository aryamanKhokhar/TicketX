package com.hamidfarmani.ticketmaster.service;

import com.hamidfarmani.ticketmaster.model.Reservation;
import com.hamidfarmani.ticketmaster.model.Seat;
import com.hamidfarmani.ticketmaster.model.User;
import com.hamidfarmani.ticketmaster.repository.ReservationRepository;
import com.hamidfarmani.ticketmaster.repository.SeatRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final RedisTemplate<String, String> redisTemplate;
    
    private static final Duration RESERVATION_TIMEOUT = Duration.ofMinutes(5);
    private static final String RESERVATION_KEY_PREFIX = "reservation:";
    private static final String SEAT_LOCK_KEY_PREFIX = "seat_lock:";

    @Transactional
    public Reservation reserveSeat(Long seatId, User user) {
        // Check if seat is already reserved in Redis
        String seatLockKey = SEAT_LOCK_KEY_PREFIX + seatId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(seatLockKey))) {
            throw new RuntimeException("Seat is already reserved");
        }

        // Get seat with pessimistic lock
        Seat seat = seatRepository.findByIdWithLock(seatId)
            .orElseThrow(() -> new RuntimeException("Seat not found"));
            
        if (!seat.isAvailable()) {
            throw new RuntimeException("Seat is not available");
        }

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setSeat(seat);
        reservation.setUser(user);
        reservation.setReservationTime(LocalDateTime.now());
        reservation.setExpirationTime(LocalDateTime.now().plus(RESERVATION_TIMEOUT));
        reservation.setActive(true);

        // Save reservation
        reservation = reservationRepository.save(reservation);

        // Set Redis keys for reservation and seat lock
        String reservationKey = RESERVATION_KEY_PREFIX + reservation.getId();
        redisTemplate.opsForValue().set(reservationKey, seatId.toString(), RESERVATION_TIMEOUT);
        redisTemplate.opsForValue().set(seatLockKey, user.getId().toString(), RESERVATION_TIMEOUT);

        return reservation;
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findByIdWithLock(reservationId);
        if (reservation == null || !reservation.isActive()) {
            throw new RuntimeException("Reservation not found or already cancelled");
        }

        // Cancel reservation
        reservation.setActive(false);
        reservationRepository.save(reservation);

        // Remove Redis keys
        String reservationKey = RESERVATION_KEY_PREFIX + reservationId;
        String seatLockKey = SEAT_LOCK_KEY_PREFIX + reservation.getSeat().getId();
        redisTemplate.delete(reservationKey);
        redisTemplate.delete(seatLockKey);
    }

    @Transactional
    public void confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findByIdWithLock(reservationId);
        if (reservation == null || !reservation.isActive()) {
            throw new RuntimeException("Reservation not found or already cancelled");
        }

        // Check if reservation has expired
        if (reservation.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reservation has expired");
        }

        // Mark seat as unavailable
        Seat seat = reservation.getSeat();
        seat.setAvailable(false);
        seatRepository.save(seat);

        // Remove Redis keys
        String reservationKey = RESERVATION_KEY_PREFIX + reservationId;
        String seatLockKey = SEAT_LOCK_KEY_PREFIX + seat.getId();
        redisTemplate.delete(reservationKey);
        redisTemplate.delete(seatLockKey);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findByUserIdAndIsActiveTrue(userId);
    }
} 