package com.adderwave.airpivot.api.ktx.dto;

import lombok.Data;

@Data
public class KtxList {
	private String tripType;
    private String start; 
    private String end;
    private String goDate; 
    private String returnDate;
    private int adult;
    private int child;
    private int infant;
}
