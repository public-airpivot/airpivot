package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "hotel_display_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelDisplayItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    @Column(nullable = false)
    private Long sectionId;

    @Column(nullable = false)
    private Integer hotelCode;

    @Builder.Default
    private Integer displayOrder = 0;
}
