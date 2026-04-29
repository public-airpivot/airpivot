package com.adderwave.airpivot.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/user/package-bookings")
public class UserPackageBookingLookupProxyController {

    private final WebClient userApiWebClient;

    public UserPackageBookingLookupProxyController(
            @Value("${api.user-base-url:http://localhost:14579}") String userApiBaseUrl
    ) {
        this.userApiWebClient = WebClient.builder()
                .baseUrl(userApiBaseUrl)
                .build();
    }

    @GetMapping(value = "/lookup", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> lookup(
            @RequestParam("reservationCode") String reservationCode,
            @RequestParam("phone") String phone
    ) {
        ResponseEntity<String> response = userApiWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/package-reservations/lookup")
                        .queryParam("reservationCode", reservationCode)
                        .queryParam("phone", phone)
                        .build())
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    @GetMapping(value = "/find", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> find(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("email") String email
    ) {
        ResponseEntity<String> response = userApiWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/package-reservations/find")
                        .queryParam("name", name)
                        .queryParam("phone", phone)
                        .queryParam("email", email)
                        .build())
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    @PostMapping(value = "/guest-cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> guestCancel(@RequestBody Map<String, Object> request) {
        ResponseEntity<String> response = userApiWebClient.post()
                .uri("/package-reservations/guest-cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    @GetMapping(value = "/my", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> myReservations(HttpSession session) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = userApiWebClient.get()
                .uri("/package-reservations/member/{memberId}", memberId)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    @GetMapping(value = "/my/{reservationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> myReservationDetail(
            @PathVariable("reservationId") Long reservationId,
            HttpSession session
    ) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = userApiWebClient.get()
                .uri("/package-reservations/member/{memberId}/{reservationId}", memberId, reservationId)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
        }

        return ResponseEntity.status(response.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
    }

    @PostMapping(value = "/my/{reservationId}/cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> cancelMyReservation(
            @PathVariable("reservationId") Long reservationId,
            HttpSession session
    ) {
        String memberId = getLoginId(session);

        if (memberId == null || memberId.isBlank()) {
            return ResponseEntity.status(401)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"message\":\"로그인이 필요합니다.\"}");
        }

        ResponseEntity<String> response = userApiWebClient.post()
                .uri("/package-reservations/member/{memberId}/{reservationId}/cancel", memberId, reservationId)
                .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                .block();

        if (response == null) {
            throw new IllegalStateException("USER API 응답이 없습니다.");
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