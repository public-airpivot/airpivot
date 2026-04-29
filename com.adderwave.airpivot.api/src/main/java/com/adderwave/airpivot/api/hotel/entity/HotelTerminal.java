package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "hotel_terminal")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelTerminal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long terminalId;

    @Column(nullable = false)
    private Integer hotelCode;

    @Column(length = 10)
    private String terminalCode;

    @Column(length = 5)
    private String terminalType;

    @Column(length = 200)
    private String terminalName;

    private Integer distance;
}
