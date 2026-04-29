package com.adderwave.airpivot.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class Qa {
    private Integer QIDX;
    
    @JsonProperty("QTITLE")
    private String QTITLE;
    
    @JsonProperty("QCONTENT")
    private String QCONTENT;
    
    @JsonProperty("QWRITER")
    private String QWRITER;
    
    @JsonProperty("QSTATUS")
    private String QSTATUS;
    
    private String QANSWER;
    private String QDATE;
    private Integer QCTN;
}
