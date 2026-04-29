package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightMarginPolicyReviewDto {
    private String airlineName;
    private String peakMonths;

    private double offMon;
    private double offTueThu;
    private double offFriSat;
    private double offSun;

    private double peakMon;
    private double peakTueThu;
    private double peakFriSat;
    private double peakSun;

    private double childDiscount;
    private double infantDiscount;

    private String specialMarginsJson;
}