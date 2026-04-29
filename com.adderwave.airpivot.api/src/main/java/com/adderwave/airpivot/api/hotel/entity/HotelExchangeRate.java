package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hotel_exchange_rate")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Builder.Default
    @Column(length = 5)
    private String currencyFrom = "EUR";

    @Builder.Default
    @Column(length = 5)
    private String currencyTo = "KRW";

    @Column(precision = 10, scale = 2)
    private BigDecimal rate;

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }
}
