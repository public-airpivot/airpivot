package com.adderwave.airpivot.api.flight.airline;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "airline_master")
@Getter
@Setter
@NoArgsConstructor
public class AirlineMaster {

    @Id
    @Column(name = "airline_code", length = 40)
    private String airlineCode;

    @Column(name = "airline_name", nullable = false, unique = true, length = 100)
    private String airlineName;

    @Column(name = "airline_group", nullable = false, length = 30)
    private String airlineGroup;

    @Column(name = "business_model", nullable = false, length = 30)
    private String businessModel;   // FSC / LCC / HYBRID / REGIONAL / CHARTER / UNKNOWN

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}