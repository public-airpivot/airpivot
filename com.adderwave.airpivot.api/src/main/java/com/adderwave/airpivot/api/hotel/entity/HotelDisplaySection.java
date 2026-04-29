package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "hotel_display_section")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelDisplaySection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sectionId;

    @Column(length = 100, nullable = false)
    private String title;

    @Column(length = 300)
    private String description;

    @Builder.Default
    private Integer displayOrder = 0;

    @Builder.Default
    private Boolean isVisible = true;

    @Builder.Default
    @Column(name = "show_on_main")
    private Boolean showOnMain = false;

    @Builder.Default
    @Column(name = "main_display_order")
    private Integer mainDisplayOrder = 0;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isVisible == null) isVisible = true;
        if (displayOrder == null) displayOrder = 0;
        if (showOnMain == null) showOnMain = false;
        if (mainDisplayOrder == null) mainDisplayOrder = 0;
    }
}
