package com.adderwave.airpivot.api.ktx.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="ktx_schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtxSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="sidx")
    private Integer sidx;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fidx", nullable = false)
    private Ktx fidx;

    @Column(name="strainno", length = 50, nullable = false)
    private String strainno; 

    @Column(name="sdeparturetime", nullable = false)
    private String sdepartureTime; 

    @Column(name="sarrivaltime", nullable = false)
    private String sarrivalTime; 
    
}