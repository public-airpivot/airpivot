package com.adderwave.airpivot.api.flight.booking;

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
@Table(name = "air_booking")
@Getter
@Setter
public class AirBooking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="booking_id")
	private Long bookingId;
	
	@Column(name = "booking_code", nullable = false, unique = true, length = 50)
	private String bookingCode;
	
	@Column(name = "member_id", nullable = false, length = 50)
    private String memberId;

	@Column(name = "trip_type", nullable = false, length = 20)
    private String tripType;

	@Column(name = "booking_status", nullable = false, length = 20)
    private String bookingStatus;

    @Column(name = "total_price", nullable = false)
    private int totalPrice;

    @Column(name = "adult_count", nullable = false)
    private int adultCount;

    @Column(name = "child_count", nullable = false)
    private int childCount;

    @Column(name = "infant_count", nullable = false)
    private int infantCount;

    @Column(name = "hold_expires_at")
    private LocalDateTime holdExpiresAt;

    @Column(name = "booker_name", length = 100)
    private String bookerName;

    @Column(name = "booker_phone", length = 50)
    private String bookerPhone;

    @Column(name = "booker_email", length = 200)
    private String bookerEmail;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}

