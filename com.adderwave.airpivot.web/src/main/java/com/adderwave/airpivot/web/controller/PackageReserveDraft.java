package com.adderwave.airpivot.web.controller;
import lombok.Data;


@Data
public class PackageReserveDraft {
	 private Long productId;
	 private String productName;
	 private String productSubtitle;
	 private String productThumbnail;
	 private Long departureId;
	 private String departureDate;
	 private String departureTime;
	 private Integer remainingSeats;
	 private Integer option1Qty;
	 private Integer option2Qty;
	 private Integer option3Qty;
	 private Integer option4Qty;
	 private Integer headcount;
	 private Integer totalPrice;
}
