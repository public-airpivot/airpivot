package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class Popup {
    private int popupNo;
    private String imagePath;
    private String linkUrl;
    private int width;
    private int height;
    private String startDate;
    private String endDate;
    private String isDisplay;
}
