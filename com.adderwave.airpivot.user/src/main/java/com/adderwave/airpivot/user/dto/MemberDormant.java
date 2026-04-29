package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MemberDormant {
    private String id;
    private String password;
    private String name;
    private LocalDateTime dormantDate;
}
