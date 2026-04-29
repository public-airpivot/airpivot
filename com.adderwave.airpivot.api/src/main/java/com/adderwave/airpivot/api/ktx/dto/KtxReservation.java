package com.adderwave.airpivot.api.ktx.dto;

import java.util.List;

import lombok.Data;

@Data
public class KtxReservation {
	private Integer sidx;
    private Integer fidx;  

    private int adultCount;
    private int childCount;
    private int infantCount;

    private String seatType;

    private List<String> selectedSeats;

    private int totalPrice;      
    private String paymentMethod;
}
