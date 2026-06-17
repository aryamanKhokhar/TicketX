package com.hamidfarmani.ticketmaster.config;

import com.hamidfarmani.ticketmaster.dto.RegisterRequest;
import com.hamidfarmani.ticketmaster.model.Event;
import com.hamidfarmani.ticketmaster.model.Seat;
import com.hamidfarmani.ticketmaster.repository.EventRepository;
import com.hamidfarmani.ticketmaster.repository.SeatRepository;
import com.hamidfarmani.ticketmaster.service.UserService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final UserService userService;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (!dataExists()) {
                createInitialData();
            }
        };
    }

    private boolean dataExists() {
        return eventRepository.count() > 0;
    }

    @Transactional
    protected void createInitialData() {
        // Create test users
        createTestUsers();

        // Create test events
        createTestEvents();
    }

    private void createTestUsers() {
        // Create admin user
        RegisterRequest adminRequest = new RegisterRequest();
        adminRequest.setEmail("admin@example.com");
        adminRequest.setPassword("admin123");
        adminRequest.setFirstName("Admin");
        adminRequest.setLastName("User");
        userService.register(adminRequest);

        // Create regular user
        RegisterRequest userRequest = new RegisterRequest();
        userRequest.setEmail("user@example.com");
        userRequest.setPassword("user123");
        userRequest.setFirstName("Regular");
        userRequest.setLastName("User");
        userService.register(userRequest);
    }

    private void createTestEvents() {
        // Create a concert event
        Event concert = createEvent(
            "Summer Music Festival 2024",
            "A spectacular summer music festival featuring top artists",
            LocalDateTime.now().plusDays(30),
            "Central Park",
            1000,
            new BigDecimal("150.00")
        );

        // Create a sports event
        Event sports = createEvent(
            "Championship Final 2024",
            "The final match of the championship",
            LocalDateTime.now().plusDays(45),
            "Sports Arena",
            5000,
            new BigDecimal("200.00")
        );

        // Create a theater event
        Event theater = createEvent(
            "Broadway Musical",
            "A spectacular Broadway musical performance",
            LocalDateTime.now().plusDays(60),
            "Grand Theater",
            800,
            new BigDecimal("180.00")
        );
    }

    private Event createEvent(String name, String description, LocalDateTime eventDateTime, 
                            String venue, int totalCapacity, BigDecimal price) {
        Event event = new Event();
        event.setName(name);
        event.setDescription(description);
        event.setEventDateTime(eventDateTime);
        event.setVenue(venue);
        event.setTotalCapacity(totalCapacity);
        event.setPrice(price);
        
        event = eventRepository.save(event);
        createSeatsForEvent(event);
        return event;
    }

    private void createSeatsForEvent(Event event) {
        List<Seat> seats = new ArrayList<>();
        int totalSeats = event.getTotalCapacity();

        // Create VIP seats (10% of total capacity)
        int vipSeats = totalSeats / 10;
        seats.addAll(createSeatsForCategory(event, vipSeats, "VIP", Seat.SeatCategory.VIP, 1.5));

        // Create BALCONY seats (20% of total capacity)
        int balconySeats = totalSeats / 5;
        seats.addAll(createSeatsForCategory(event, balconySeats, "BAL", Seat.SeatCategory.BALCONY, 0.8));

        // Create GENERAL seats (remaining capacity)
        int generalSeats = totalSeats - vipSeats - balconySeats;
        seats.addAll(createSeatsForCategory(event, generalSeats, "GEN", Seat.SeatCategory.GENERAL, 1.0));

        seatRepository.saveAll(seats);
    }

    private List<Seat> createSeatsForCategory(Event event, int count, String prefix, 
                                            Seat.SeatCategory category, double priceMultiplier) {
        return IntStream.rangeClosed(1, count)
            .mapToObj(i -> {
                Seat seat = new Seat();
                seat.setEvent(event);
                seat.setSeatNumber(String.format("%s-%03d", prefix, i));
                seat.setCategory(category);
                seat.setPrice(event.getPrice().multiply(new BigDecimal(priceMultiplier)));
                seat.setAvailable(true);
                return seat;
            })
            .toList();
    }
} 