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
@Table(name = "air_booking_segment")
@Getter
@Setter
public class AirBookingSegment {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "segment_id")
    private Long segmentId;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "direction", nullable = false, length = 20)
    private String direction;   // OUTBOUND / INBOUND

    @Column(name = "flight_id", nullable = false)
    private Long flightId;

    @Column(name = "seat_count", nullable = false)
    private int seatCount;

    @Column(name = "adult_price", nullable = false)
    private int adultPrice;

    @Column(name = "child_price", nullable = false)
    private int childPrice;

    @Column(name = "infant_price", nullable = false)
    private int infantPrice;

    @Column(name = "total_price", nullable = false)
    private int totalPrice;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
