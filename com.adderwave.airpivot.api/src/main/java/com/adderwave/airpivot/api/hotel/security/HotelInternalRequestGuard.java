package com.adderwave.airpivot.api.hotel.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class HotelInternalRequestGuard {

    public static final String HEADER_NAME = "X-Airpivot-Hotel-Proxy-Key";

    @Value("${hotel.proxy.key}")
    private String expectedKey;

    public void validate(String requestKey) {
        if (requestKey == null || !requestKey.equals(expectedKey)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "유효하지 않은 호텔 내부 요청입니다.");
        }
    }
}
