package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightResponseDto {
    private Long id;
    private String airline;
    private String flightNo;
    private String depAirportCode;
    private String arrAirportCode;

    private String flightDate;
    private String depTime;
    private String arrTime;
    private String depZoneId;
    private String arrZoneId;
    
    private int adultFare;
    private int childFare;
    private int infantFare;
    
    private int durationMinutes;
    
    private int availableSeats;
    private String stopSale;
    private String bookingStatus;
}