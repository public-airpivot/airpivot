package com.adderwave.airpivot.api.flight.inventory;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "flight_inventory")
@Getter
@Setter
public class FlightInventory {
	@Id
    @Column(name = "flight_id")
    private Long flightId;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "reserved_seats", nullable = false)
    private int reservedSeats;

    @Column(name = "held_seats", nullable = false)
    private int heldSeats;

    @Column(name = "stop_sale", nullable = false, length = 1)
    private String stopSale = "N";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public int getAvailableSeats() {
        return totalSeats - reservedSeats - heldSeats;
    }
}
