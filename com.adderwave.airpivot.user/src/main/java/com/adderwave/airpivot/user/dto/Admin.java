package com.adderwave.airpivot.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Admin {
    private String aid;
    private String apw;
    private String aname;
    private String aemail;
    private String aphone;
    private String arole;
    private String passwordChanged;
    private LocalDateTime createdAt;
}
