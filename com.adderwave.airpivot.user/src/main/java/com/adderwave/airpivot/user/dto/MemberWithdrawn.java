package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MemberWithdrawn {
    private String id;
    private LocalDateTime withdrawalDate;
    private String withdrawalType;
    private String withdrawalReason;
}
