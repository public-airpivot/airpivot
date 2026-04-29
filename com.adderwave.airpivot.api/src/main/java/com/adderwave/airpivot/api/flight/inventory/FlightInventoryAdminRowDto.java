package com.adderwave.airpivot.api.flight.inventory;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FlightInventoryAdminRowDto {
    private Long flightId;
    private String airline;
    private String flightNo;
    private String depAirportCode;
    private String arrAirportCode;
    private LocalDate flightDate;
    private LocalDateTime depTime;
    private LocalDateTime arrTime;

    private int totalSeats;
    private int reservedSeats;
    private int heldSeats;
    private int availableSeats;
    private String stopSale;
    private String bookingStatus;
}