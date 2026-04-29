package com.adderwave.airpivot.api.ktx.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="ktx_booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KtxBooking {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bidx;

    @Column(length = 50)
    private String bid;

    @Column(nullable = false, length = 50)
    private String bname;

    @Column(nullable = false, length = 100)
    private String bemail;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "char(13) default '000-0000-0000'")
    private String btel = "000-0000-0000";

    @Column(nullable = false, unique = true, length = 20)
    private String bresno;

    @Column(nullable = false)
    private Integer bpay;

    @Column(nullable = false, length = 20)
    private String btrainno;

    @Column(length = 20)
    private String breturntrainno;

    @Column(nullable = false, length = 20)
    private String btraintype;

    @Column(nullable = false, length = 30)
    private String bstart;

    @Column(nullable = false, length = 30)
    private String bend;

    @Column(nullable = false, length = 20)
    private String bgodate;
    
    @Column(length = 20)
    private String bgotime;

    @Column(length = 20)
    private String breturndate;
    
    @Column(length = 20)
    private String breturntime;

    @Builder.Default
    @Column(columnDefinition = "int default 0")
    private Integer badult = 0;

    @Builder.Default
    @Column(columnDefinition = "int default 0")
    private Integer bchild = 0;

    @Builder.Default
    @Column(columnDefinition = "int default 0")
    private Integer binfant = 0;

    @Column(nullable = false, length = 20)
    private String bseatclass;

    @Column(length = 20)
    private String breturnseatclass;

    @Column(nullable = false, length = 200)
    private String bseat;

    @Column(length = 200)
    private String breturnseat;

    @Builder.Default
    @Column(columnDefinition = "timestamp default current_timestamp")
    private LocalDateTime bdate = LocalDateTime.now();
    
    @Transient
    private String tripType;

    @Transient
    private Integer goFidx;

    @Transient
    private Integer returnFidx;
    
}
