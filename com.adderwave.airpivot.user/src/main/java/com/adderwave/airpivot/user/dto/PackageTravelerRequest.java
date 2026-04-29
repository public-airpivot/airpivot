package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class PackageTravelerRequest {
    private String travelerType;
    private String lastNameKo;
    private String firstNameKo;
    private String lastNameEn;
    private String firstNameEn;
    private String birthDate;
    private Integer sortOrder;
}
