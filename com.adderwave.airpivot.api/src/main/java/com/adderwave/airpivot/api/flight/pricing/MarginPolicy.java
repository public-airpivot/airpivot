package com.adderwave.airpivot.api.flight.pricing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "air_margin_policy")
@Getter
@Setter
public class MarginPolicy {

	@Id
	private String airlineName;
	private String peakMonths;
	private double offMon, offTueThu, offFriSat, offSun;
	private double peakMon, peakTueThu, peakFriSat, peakSun;
    private double childDiscount, infantDiscount;
    
    @Column(columnDefinition = "TEXT")
    private String specialMarginsJson;
}
