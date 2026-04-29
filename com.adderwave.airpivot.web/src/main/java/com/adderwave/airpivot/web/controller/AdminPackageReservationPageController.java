package com.adderwave.airpivot.web.controller;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

@Controller
@RequestMapping("/admin/package-reservations")
public class AdminPackageReservationPageController {

    @Value("${api.user-url}")
    private String userApiUrl;

    @GetMapping
    public String packageReservationList(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "searchType", required = false) String searchType,
            @RequestParam(name = "searchKeyword", required = false) String searchKeyword,
            Model m) {
    	 m.addAttribute("pageTitle", "상품예약 관리");

        try {
            Map<String, Object> response = WebClient.create(userApiUrl)
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/admin/package-reservations")
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .queryParamIfPresent("status", Optional.ofNullable(status))
                            .queryParamIfPresent("searchType", Optional.ofNullable(searchType))
                            .queryParamIfPresent("searchKeyword", Optional.ofNullable(searchKeyword))
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            m.addAttribute("list", response.getOrDefault("list", Collections.emptyList()));
            m.addAttribute("totalCount", response.getOrDefault("totalCount", 0));
            m.addAttribute("currentPage", response.getOrDefault("currentPage", 1));
            m.addAttribute("size", response.getOrDefault("size", 10));
            m.addAttribute("totalPages", response.getOrDefault("totalPages", 1));
            m.addAttribute("status", response.getOrDefault("status", ""));
            m.addAttribute("searchType", response.getOrDefault("searchType", "reserverName"));
            m.addAttribute("searchKeyword", response.getOrDefault("searchKeyword", ""));
        } catch (Exception e) {
            m.addAttribute("list", Collections.emptyList());
            m.addAttribute("totalCount", 0);
            m.addAttribute("currentPage", page);
            m.addAttribute("size", size);
            m.addAttribute("totalPages", 1);
            m.addAttribute("status", status == null ? "" : status);
            m.addAttribute("searchType", searchType == null ? "reserverName" : searchType);
            m.addAttribute("searchKeyword", searchKeyword == null ? "" : searchKeyword);
            m.addAttribute("errorMessage", "예약 목록을 불러오지 못했습니다.");
        }

        return "admin/package_reservation_list";
    }

    @GetMapping("/{reservationId}")
    public String packageReservationDetail(
            @PathVariable(name = "reservationId") Long reservationId,
            Model m) {
    	 m.addAttribute("pageTitle", "상품예약 상세 관리");
        try {
            Map<String, Object> detail = WebClient.create(userApiUrl)
                    .get()
                    .uri("/admin/package-reservations/{id}", reservationId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            m.addAttribute("detail", detail);
        } catch (Exception e) {
            m.addAttribute("errorMessage", "예약 상세를 불러오지 못했습니다.");
        }

        return "admin/package_reservation_detail";
    }

    @PostMapping("/{reservationId}/status")
    public String updateStatus(
            @PathVariable(name = "reservationId") Long reservationId,
            @RequestParam(name = "reservationStatus") String reservationStatus) {

        WebClient.create(userApiUrl)
                .put()
                .uri("/admin/package-reservations/{id}/status", reservationId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("reservationStatus", reservationStatus))
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return "redirect:/admin/package-reservations/" + reservationId;
    }

    @PostMapping("/{reservationId}/cancel")
    public String cancelReservation(
            @PathVariable(name = "reservationId") Long reservationId,
            @RequestParam(name = "cancelReason", required = false) String cancelReason) {

        WebClient.create(userApiUrl)
                .post()
                .uri("/admin/package-reservations/{id}/cancel", reservationId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("cancelReason", cancelReason == null ? "" : cancelReason))
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return "redirect:/admin/package-reservations/" + reservationId;
    }
}