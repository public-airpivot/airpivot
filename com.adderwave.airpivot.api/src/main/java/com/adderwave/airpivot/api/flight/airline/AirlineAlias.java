package com.adderwave.airpivot.api.flight.airline;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "airline_alias")
@Getter
@Setter
@NoArgsConstructor
public class AirlineAlias {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "alias_name", nullable = false, unique = true, length = 100)
	private String aliasName;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "airline_code", nullable = false)
	private AirlineMaster airlineMaster;
	
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;
}
