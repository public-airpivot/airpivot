package com.adderwave.airpivot.web.controller;

import java.util.List;

import lombok.Data;

@Data
public class AirportGroupDto {
    private String regionCode;
    private String regionName;
    private List<AirportOptionDto> airports;
}