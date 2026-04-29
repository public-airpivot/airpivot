package com.adderwave.airpivot.user.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class LiveVideo {

	private Long liveVideoId;
	private String title;
	private String description;
	private String youtubeUrl;
	private String liveLabel;
	private String benefitsText;
	private Integer displayOrder;
	private String isDisplay;
	
	private List<String> benefits = new ArrayList<>();
    private List<LiveVideoProductLink> products = new ArrayList<>();
}
