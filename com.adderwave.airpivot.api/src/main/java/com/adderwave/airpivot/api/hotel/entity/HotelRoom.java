package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;

@Entity
@Table(name = "hotel_room")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomId;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 50)
    private String roomCode;

    @Column(length = 200)
    private String roomName;

    @Column(length = 10)
    private String roomType;

    @Column(length = 100)
    private String roomTypeName;

    @Column(length = 50)
    private String characteristic;

    @Column(length = 200)
    private String characteristicName;

    private Integer minPax;
    private Integer maxPax;
    private Integer maxAdults;
    private Integer maxChildren;

    @Column(precision = 8, scale = 2)
    private BigDecimal roomSize;

    @Column(length = 10)
    private String boardCode;

    @Column(length = 100)
    private String boardName;

    @Column(precision = 12, scale = 2)
    private BigDecimal baseNetPrice;

    @Builder.Default
    @Column(columnDefinition = "INT DEFAULT 3")
    private Integer availableRooms = 3;
}
