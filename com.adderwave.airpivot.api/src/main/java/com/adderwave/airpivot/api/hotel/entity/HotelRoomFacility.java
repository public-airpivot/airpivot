package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "hotel_room_facility")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelRoomFacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 50)
    private String roomCode;

    private Integer facilityCode;

    @Column(length = 200)
    private String description;

    private Boolean yesOrNo;

    private Boolean isFree;

    private Integer number;
}
