package com.hamidfarmani.ticketmaster.dto;

import com.hamidfarmani.ticketmaster.model.Event;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class EventDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime eventDateTime;
    private String venue;
    private Integer totalCapacity;
    private BigDecimal price;
    private List<SeatDTO> seats;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static EventDTO fromEntity(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setName(event.getName());
        dto.setDescription(event.getDescription());
        dto.setEventDateTime(event.getEventDateTime());
        dto.setVenue(event.getVenue());
        dto.setTotalCapacity(event.getTotalCapacity());
        dto.setPrice(event.getPrice());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        
        if (event.getSeats() != null) {
            dto.setSeats(event.getSeats().stream()
                .map(SeatDTO::fromEntity)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
} 