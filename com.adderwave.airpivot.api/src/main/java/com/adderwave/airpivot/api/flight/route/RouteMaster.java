package com.adderwave.airpivot.api.flight.route;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="route_master")
@Getter
@Setter
@NoArgsConstructor
public class RouteMaster {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "dep_airport", nullable = false, length = 10)
	private String depAirport;
	
	@Column(name = "arr_airport", nullable = false, length = 10)
	private String arrAirport;
	
	@Column(name = "duration_minutes", nullable = false)
	private Integer durationMinutes;
	
	@Column(name = "dep_zone_id", nullable = false, length = 60)
    private String depZoneId;

    @Column(name = "arr_zone_id", nullable = false, length = 60)
    private String arrZoneId;
	
	@Column(name = "is_verified", nullable = false)
	private boolean isVerified;
}
