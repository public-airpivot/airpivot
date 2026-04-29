package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "hotel_interest_point")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelInterestPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pointId;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 200)
    private String poiName;

    private Integer distance;

    private Integer facilityCode;
}
