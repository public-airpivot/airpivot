package com.adderwave.airpivot.user.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Estimate {
    private Long estimateNo;
    private String startDate;
    private String endDate;
    private String customerName;
    private String country;
    private String phone;
    private String email;
    private String travelType;
    private int adultCount;
    private int childCount;
    private int infantCount;
    private String flightPref;
    private String accomPref;
    private String vehiclePref;
    private String schedulePref;
    private String requests;
    private String status;
    private String adminMemo;
    private LocalDateTime regDate;
}