package com.adderwave.airpivot.web.controller;

import java.util.List;

import lombok.Data;

@Data
public class AirBookingReserveInfoRequest {
	private String bookerName;
    private String bookerPhone;
    private String bookerEmail;
    private List<AirPassengerRequest> passengers;
}
