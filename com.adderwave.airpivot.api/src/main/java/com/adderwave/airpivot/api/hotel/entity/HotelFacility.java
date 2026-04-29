package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;

@Entity
@Table(name = "hotel_facility")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelFacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long facilityId;

    @Column(nullable = false)
    private Integer hotelCode;

    private Integer facilityGroup;

    private Integer facilityCode;

    @Column(length = 200)
    private String description;

    @Column(precision = 12, scale = 2)
    private BigDecimal valueNumber;

    @Column(length = 10)
    private String valueCurrency;

    @Column(length = 10)
    private String timeFrom;

    @Column(length = 10)
    private String timeTo;

    private Boolean isFree;

    private Boolean yesOrNo;
}
