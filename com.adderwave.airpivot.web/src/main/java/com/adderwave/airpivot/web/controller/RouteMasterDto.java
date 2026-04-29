package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class RouteMasterDto {
    private Long id;
    private String depAirport;
    private String arrAirport;
    private Integer durationMinutes;
    private String depZoneId;
    private String arrZoneId;
    private boolean isVerified;
}