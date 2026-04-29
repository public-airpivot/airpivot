package com.adderwave.airpivot.api.flight.booking;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AirBookingGuestCancelRequest {
    private String bookingCode;
    private String phone;
}