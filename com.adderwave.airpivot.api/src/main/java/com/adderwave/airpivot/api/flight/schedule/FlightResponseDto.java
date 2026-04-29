package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

//dep와 arr zone id까지 같이 태워보냄

@Data
public class FlightResponseDto {

    private Long id;
    private String airline;
    private String flightNo;
    private String depAirportCode;
    private String arrAirportCode;
    private LocalDate flightDate;
    private LocalDateTime depTime;
    private LocalDateTime arrTime;
    private String depZoneId;
    private String arrZoneId;


    private int durationMinutes;

    
    private int adultFare;
    private int childFare;
    private int infantFare;
    
    private int availableSeats;
    private String stopSale;
    private String bookingStatus;

    public FlightResponseDto(
            Long id,
            String airline,
            String flightNo,
            String depAirportCode,
            String arrAirportCode,
            LocalDate flightDate,
            LocalDateTime depTime,
            LocalDateTime arrTime,
            String depZoneId,
            String arrZoneId,
            int adultFare,
            int childFare,
            int infantFare,
            int durationMinutes,
            int availableSeats,
            String stopSale,
            String bookingStatus
    ) {
        this.id = id;
        this.airline = airline;
        this.flightNo = flightNo;
        this.depAirportCode = depAirportCode;
        this.arrAirportCode = arrAirportCode;
        this.flightDate = flightDate;
        this.depTime = depTime;
        this.arrTime = arrTime;
        this.depZoneId = depZoneId;
        this.arrZoneId = arrZoneId;
        this.adultFare = adultFare;
        this.childFare = childFare;
        this.infantFare = infantFare;
        this.durationMinutes = durationMinutes;
        this.availableSeats = availableSeats;
        this.stopSale = stopSale;
        this.bookingStatus = bookingStatus;
    }
}