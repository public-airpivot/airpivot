package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "flight_schedule",
uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_flight_schedule_natural",
                columnNames = {
                        "source_system",
                        "flight_no",
                        "flight_date",
                        "dep_airport_code",
                        "arr_airport_code",
                        "dep_time",
                        "arr_time"
                }
        )
})
@Getter
@Setter
@NoArgsConstructor
public class Flight {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "source_system", nullable = false, length = 20)
    private String sourceSystem; // KAC / IIAC
	
	@Column(name="airline", nullable = false)
	private String airline;
	
	@Column(name="flight_no", nullable = false)
	private String flightNo;
	
	@Column(name="dep_airport_code", nullable = false, length = 10)
	private String depAirportCode;
	
	@Column(name="arr_airport_code", nullable = false, length = 10)
	private String arrAirportCode;
	
	@Column(name="flight_date", nullable = false)
	private LocalDate flightDate;
	
	@Column(name = "dep_time", nullable = false)
	private LocalDateTime deptime;
	
	@Column(name = "arr_time", nullable = false)
    private LocalDateTime arrTime; 

    @Column(name = "flight_type", nullable = false, length = 15)
    private String flightType; 

    @Column(name = "is_sellable", nullable = false)
    private boolean isSellable; 
}







