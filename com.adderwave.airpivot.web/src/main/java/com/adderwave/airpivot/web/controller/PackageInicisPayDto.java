package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class PackageInicisPayDto {

	    private Long reservationId;
	    private String reservationCode;

	    private String mid;
	    private String oid;
	    private String price;
	    private String timestamp;
	    private String signature;
	    private String verification;
	    private String mKey;

	    private String goodName;
	    private String buyerName;
	    private String buyerTel;
	    private String buyerEmail;

	    private String returnUrl;
	    private String closeUrl;
	    private String gopayMethod;
}
