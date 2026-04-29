package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightRouteFareReviewDto {
    private String departure;
    private String arrival;
    private String airline;
    private int baseFare;
    private boolean policyExists;
}