package com.adderwave.airpivot.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/user/air-bookings")
public class UserAirBookingLookupProxyController {

    private final WebClient airApiWebClient;

    public UserAirBookingLookupProxyController(
            @Value("${api.air-base-url:http://localhost:14580}") String airApiBaseUrl
    ) {
        this.airApiWebClient = WebClient.builder()
                .baseUrl(airApiBaseUrl)
                .build();
    }

    /**
     * 비회원 직접 조회
     * /user/air-bookings/lookup?bookingCode=...&phone=...
     */
    @GetMapping(value = "/lookup", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> lookup(
            @RequestParam("bookingCode") String bookingCode,
            @RequestParam("phone") String phone
    ) {
        ResponseEntity<String> response = airApiWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/air-bookings/lookup")
                        .queryParam("bookingCode", bookingCode)
                        .queryParam("phone", phone)
                        .build())
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    /**
     * 비회원 예약번호 찾기
     * /user/air-bookings/find?name=...&phone=...&email=...
     */
    @GetMapping(value = "/find", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> find(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("email") String email
    ) {
        ResponseEntity<String> response = airApiWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/air-bookings/find")
                        .queryParam("name", name)
                        .queryParam("phone", phone)
                        .queryParam("email", email)
                        .build())
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    /**
     * 비회원 예약 취소
     * /user/air-bookings/guest-cancel
     */
    @PostMapping(value = "/guest-cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> guestCancel(@RequestBody Map<String, Object> request) {
        ResponseEntity<String> response = airApiWebClient.post()
                .uri("/air-bookings/guest-cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    /**
     * 로그인 회원 예약 목록
     * /user/air-bookings/my
     */
    @GetMapping(value = "/my", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> myBookings(HttpSession session) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = airApiWebClient.get()
                .uri("/air-bookings/member/{memberId}", memberId)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    /**
     * 로그인 회원 예약 상세
     * /user/air-bookings/my/{bookingCode}
     */
    @GetMapping(value = "/my/{bookingCode}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> myBookingDetail(
            @PathVariable("bookingCode") String bookingCode,
            HttpSession session
    ) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = airApiWebClient.get()
                .uri("/air-bookings/member/{memberId}/{bookingCode}", memberId, bookingCode)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    /**
     * 로그인 회원 예약 취소
     * /user/air-bookings/my/{bookingCode}/cancel
     */
    @PostMapping(value = "/my/{bookingCode}/cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> cancelMyBooking(
            @PathVariable("bookingCode") String bookingCode,
            HttpSession session
    ) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = airApiWebClient.post()
                .uri("/air-bookings/member/{memberId}/{bookingCode}/cancel", memberId, bookingCode)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("AIR API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    private String getLoginId(HttpSession session) {
        Object loginId = session.getAttribute("id");
        return loginId == null ? null : loginId.toString();
    }
}