package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProductDeparture {
    private Long departureId;
    private Long productId;
    private LocalDate departureDate;
    private String departureTime;
    private String status;
    private Integer minSeats;
    private Integer maxSeats;
    private Integer reservedSeats;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
