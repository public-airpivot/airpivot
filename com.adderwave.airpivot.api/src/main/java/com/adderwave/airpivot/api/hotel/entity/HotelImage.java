package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "hotel_image")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long imageId;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 500)
    private String imagePath;

    @Column(length = 500)
    private String originPath;

    @Column(length = 10)
    private String imageType;

    @Column(length = 50)
    private String roomCode;

    private Integer visualOrder;
}
