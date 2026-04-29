package com.adderwave.airpivot.api.ktx.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KtxMoney {
	private int totalStandard;
    private int totalSpecial; 
    private int totalSuperior; 

    private int totalFreeSeat; 
    private int totalStanding;
}
