package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightInventoryAdminRowDto {
    private Long flightId;
    private String airline;
    private String flightNo;
    private String depAirportCode;
    private String arrAirportCode;
    private String flightDate;
    private String depTime;
    private String arrTime;

    private int totalSeats;
    private int reservedSeats;
    private int heldSeats;
    private int availableSeats;
    private String stopSale;
    private String bookingStatus;
}