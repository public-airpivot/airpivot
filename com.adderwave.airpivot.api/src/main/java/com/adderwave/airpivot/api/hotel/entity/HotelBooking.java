package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hotel_booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @Column(length = 20, unique = true, nullable = false)
    private String bookingNo;

    @Column(length = 50)
    private String memberId;

    @Column(length = 100)
    private String guestNameEn;

    @Column(length = 50)
    private String guestLastNameEn;

    @Column(length = 50)
    private String guestFirstNameEn;

    @Column(length = 50)
    private String guestNameKo;

    @Column(length = 20)
    private String guestPhone;

    @Column(length = 100)
    private String guestEmail;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 50)
    private String roomCode;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private Integer adults;

    @Builder.Default
    private Integer children = 0;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal appliedRate;

    @Builder.Default
    @Column(length = 20)
    private String bookingStatus = "예약완료";

    private LocalDate cancelDeadline;

    @Column(length = 100)
    private String hotelbedsRef;

    @Column(length = 30)
    private String hotelbedsStatus;

    @Column(length = 100)
    private String hotelbedsCancelRef;

    @Column(length = 200)
    private String cancelReason;

    private LocalDateTime cancelledAt;

    @Column(length = 20)
    private String arrivalTime;

    @Column(length = 20)
    private String smokingPreference;

    @Column(length = 500)
    private String specialRequest;

    @Column(length = 20)
    private String paymentMethod;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (bookingStatus == null) bookingStatus = "예약완료";
        if (children == null) children = 0;
        cancelDeadline = checkIn.minusDays(2);
    }
}
