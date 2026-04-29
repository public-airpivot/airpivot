package com.adderwave.airpivot.user.dto;

import java.util.List;

import lombok.Data;

@Data
public class PackageReservationCreateRequest {

	private Long productId;
	private Long departureId;
	private String memberId;
	private String departureDate;
	private String departureTime;

    private Integer option1Qty;
    private Integer option2Qty;
    private Integer option3Qty;
    private Integer option4Qty;

    private Integer headcount;
    private Integer totalPrice;

    private String reserverName;
    private String reserverPhone;
    private String reserverEmail;

    private List<PackageTravelerRequest> travelers;
}
