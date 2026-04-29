package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Member {
    private String id;
    private String password;
    private String name;
    private String country;
    private String phone;
    private String email;
    private String postalCode;
    private String address;
    private String addressDetail;
    private String remarks;
    private String status;
    private LocalDateTime joinDate;
    private LocalDateTime lastLogin;
    private String memberType;   // 내국인/외국인 구분
    private String agreeTerms;   // 이용약관 동의 (Y/N)
    private String agreePrivacy; // 개인정보취급방침 동의 (Y/N)
    private String agreeTravel;  // 여행약관 동의 (Y/N)
}
