package com.adderwave.airpivot.web.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.reactive.function.client.WebClient;

@Controller
@RequestMapping("/admin/air-bookings")
public class AdminAirBookingController {

    private final WebClient webClient = WebClient.create("http://localhost:14580");

    @GetMapping
    public String bookingListPage(Model model) {
        model.addAttribute("pageTitle", "항공 예약 관리");
        return "admin/air_booking_list";
    }

    @GetMapping("/{bookingCode}")
    public String bookingDetailPage(
            @PathVariable("bookingCode") String bookingCode,
            Model model
    ) {
        model.addAttribute("pageTitle", "항공 예약 상세");
        model.addAttribute("bookingCode", bookingCode);
        return "admin/air_booking_detail";
    }

    @ResponseBody
    @GetMapping("/list")
    public ResponseEntity<List<AirBookingAdminListRowDto>> getBookingList(
            @RequestParam(value = "bookingCode", required = false) String bookingCode,
            @RequestParam(value = "memberId", required = false) String memberId,
            @RequestParam(value = "bookingStatus", required = false) String bookingStatus,
            @RequestParam(value = "fromDate", required = false) String fromDate,
            @RequestParam(value = "toDate", required = false) String toDate,
            @RequestParam(value = "limit", defaultValue = "100") int limit
    ) {
        List<AirBookingAdminListRowDto> result = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/admin/air-bookings")
                        .queryParamIfPresent("bookingCode", optionalValue(bookingCode))
                        .queryParamIfPresent("memberId", optionalValue(memberId))
                        .queryParamIfPresent("bookingStatus", optionalValue(bookingStatus))
                        .queryParamIfPresent("fromDate", optionalValue(fromDate))
                        .queryParamIfPresent("toDate", optionalValue(toDate))
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AirBookingAdminListRowDto>>() {})
                .block();

        return ResponseEntity.ok(result == null ? Collections.emptyList() : result);
    }

    @ResponseBody
    @GetMapping("/detail/{bookingCode}")
    public ResponseEntity<AirBookingAdminDetailResponse> getBookingDetail(
            @PathVariable("bookingCode") String bookingCode
    ) {
        AirBookingAdminDetailResponse response = webClient.get()
                .uri("/admin/air-bookings/{bookingCode}", bookingCode)
                .retrieve()
                .bodyToMono(AirBookingAdminDetailResponse.class)
                .block();

        return ResponseEntity.ok(response);
    }

    @ResponseBody
    @PostMapping("/{bookingCode}/confirm")
    public ResponseEntity<String> confirmBooking(
            @PathVariable("bookingCode") String bookingCode
    ) {
        String response = webClient.post()
                .uri("/admin/air-bookings/{bookingCode}/confirm", bookingCode)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return ResponseEntity.ok(response == null ? "관리자 예약 확정 완료" : response);
    }

    @ResponseBody
    @PostMapping("/{bookingCode}/cancel")
    public ResponseEntity<String> cancelBooking(
            @PathVariable("bookingCode") String bookingCode
    ) {
        String response = webClient.post()
                .uri("/admin/air-bookings/{bookingCode}/cancel", bookingCode)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return ResponseEntity.ok(response == null ? "관리자 예약 취소 완료" : response);
    }

    private Optional<String> optionalValue(String value) {
        return (value == null || value.isBlank())
                ? Optional.empty()
                : Optional.of(value.trim());
    }
}