package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class Banner {
	private Integer BIDX;
	private String BTYPE; // MAIN, AD, FL, HERO
    private String BIMG;
    private String BSMALL;
    private String BLARGE;
    private String BURL;
    private String BUSE;
    private String BTARGET;
    private String BDATE;

    // HERO 전용 필드 (BTYPE='HERO'일 때만 사용)
    private String BTAB;        // hotel / air / ktx / package
    private String BLAYER;      // primary(1차) / secondary(2차)
    private java.math.BigDecimal BFOCUS_X;  // 0.00 ~ 100.00
    private java.math.BigDecimal BFOCUS_Y;  // 0.00 ~ 100.00
    private java.math.BigDecimal BROTATE;   // -30.0 ~ +30.0
    private Integer BDARKEN;    // 0 ~ 100. 히어로 배경 위 검은 레이어 투명도(%). 0이면 오버레이 없음
    private Integer BSIZE_L;    // -2 ~ +2. 헤드라인(큰글자) 크기 조정 레벨
    private Integer BSIZE_S;    // -2 ~ +2. 서브카피(작은글자) 크기 조정 레벨
    private Integer BPOSX;      // -2 ~ +2. 카피 가로 위치 오프셋 (레벨당 8px)
    private Integer BPOSY;      // -2 ~ +2. 카피 세로 위치 오프셋 (레벨당 8px)
}
