package com.adderwave.airpivot.user.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class LiveVideoSaveRequest {
    private String title;
    private String description;
    private String youtubeUrl;
    private String liveLabel;
    private String benefitsText;
    private Integer displayOrder;
    private String isDisplay;

    private List<LiveVideoProductLink> products = new ArrayList<>();
}