package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "air_booking_passenger")
@Getter
@Setter
public class AirBookingPassenger {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "passenger_id")
	private Long passengerId;
	
	@Column(name = "booking_id", nullable = false)
	private Long bookingId;
	
	@Column(name = "passenger_type", nullable = false, length = 20)
    private String passengerType;   // ADULT / CHILD / INFANT

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "gender", length = 10)
    private String gender;          // M / F

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}

