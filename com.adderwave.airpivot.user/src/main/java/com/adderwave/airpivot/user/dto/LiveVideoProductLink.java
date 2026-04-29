package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class LiveVideoProductLink {

	private Long liveVideoProductMapId;
	private Long liveVideoId;
    private Long productId;
    private Integer displayOrder;
    private String isDisplay;

    // 조회용
    private String productName;
    private String productThumbnail;
    private String productSummary;
}
