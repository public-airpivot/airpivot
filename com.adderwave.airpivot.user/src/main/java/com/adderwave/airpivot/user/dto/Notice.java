package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class Notice {
	private int noticeNo;
	private String title;
	private String author;
	private String content;
	private String filePath;
	private String fileName;
	private int viewCount;
	private String regDate;
}
