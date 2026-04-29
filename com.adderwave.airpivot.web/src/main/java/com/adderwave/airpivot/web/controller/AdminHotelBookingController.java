package com.adderwave.airpivot.web.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin/hotel-bookings")
public class AdminHotelBookingController {

    private static final String INTERNAL_HEADER = "X-Airpivot-Hotel-Proxy-Key";
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<Map<String, Object>>() {};

    @Value("${api.api-url}")
    private String apiUrl;

    @Value("${hotel.proxy.key}")
    private String hotelProxyKey;

    private WebClient wc;

    @PostConstruct
    void init() {
        this.wc = WebClient.builder()
                .baseUrl(apiUrl + "/api/hotel/booking")
                .defaultHeader(INTERNAL_HEADER, hotelProxyKey)
                .build();
    }

    @GetMapping
    public String list(@RequestParam(value = "page", defaultValue = "1") int page,
                       @RequestParam(value = "size", defaultValue = "10") int size,
                       @RequestParam(value = "searchType", required = false) String searchType,
                       @RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "memberType", required = false) String memberType,
                       @RequestParam(value = "checkInFrom", required = false) String checkInFrom,
                       @RequestParam(value = "checkInTo", required = false) String checkInTo,
                       Model m) {
        m.addAttribute("pageTitle", "숙소 예약내역");
        m.addAttribute("currentMenu", "호텔 예약 관리");
        m.addAttribute("menuGroup", "숙소 관리");

        Map<String, Object> response = null;
        Map<String, Object> stats = null;
        try {
            response = wc.get()
                    .uri(uri -> uri.path("/admin/list")
                            .queryParam("page", page)
                            .queryParam("size", size)
                            .queryParamIfPresent("searchType", Optional.ofNullable(searchType))
                            .queryParamIfPresent("keyword", Optional.ofNullable(keyword))
                            .queryParamIfPresent("status", Optional.ofNullable(status))
                            .queryParamIfPresent("memberType", Optional.ofNullable(memberType))
                            .queryParamIfPresent("checkInFrom", Optional.ofNullable(checkInFrom))
                            .queryParamIfPresent("checkInTo", Optional.ofNullable(checkInTo))
                            .build())
                    .retrieve()
                    .bodyToMono(MAP_TYPE)
                    .block();
            stats = wc.get()
                    .uri("/admin/stats")
                    .retrieve()
                    .bodyToMono(MAP_TYPE)
                    .block();
        } catch (Exception e) {
            m.addAttribute("errorMessage", "예약 목록을 불러오지 못했습니다.");
        }

        if (response == null) response = Collections.emptyMap();
        if (stats == null) stats = Collections.emptyMap();

        m.addAttribute("list", response.getOrDefault("list", Collections.emptyList()));
        m.addAttribute("totalCount", response.getOrDefault("totalCount", 0));
        m.addAttribute("currentPage", response.getOrDefault("currentPage", page));
        m.addAttribute("size", response.getOrDefault("size", size));
        m.addAttribute("totalPages", response.getOrDefault("totalPages", 1));

        m.addAttribute("statsTotal", stats.getOrDefault("total", 0));
        m.addAttribute("statsConfirmed", stats.getOrDefault("confirmed", 0));
        m.addAttribute("statsCancelled", stats.getOrDefault("cancelled", 0));
        m.addAttribute("statsRealtime", stats.getOrDefault("realtime", 0));
        m.addAttribute("statsDummy", stats.getOrDefault("dummy", 0));

        m.addAttribute("searchType", searchType == null ? "all" : searchType);
        m.addAttribute("keyword", keyword == null ? "" : keyword);
        m.addAttribute("status", status == null ? "" : status);
        m.addAttribute("memberType", memberType == null ? "" : memberType);
        m.addAttribute("checkInFrom", checkInFrom == null ? "" : checkInFrom);
        m.addAttribute("checkInTo", checkInTo == null ? "" : checkInTo);

        return "admin/hotel_booking_list";
    }

    @GetMapping("/{bookingNo}")
    public String detail(@PathVariable("bookingNo") String bookingNo, Model m) {
        m.addAttribute("pageTitle", "숙소 예약 상세");
        m.addAttribute("currentMenu", "호텔 예약 관리");
        m.addAttribute("menuGroup", "숙소 관리");

        try {
            Map<String, Object> detail = wc.get()
                    .uri("/admin/{bookingNo}", bookingNo)
                    .retrieve()
                    .bodyToMono(MAP_TYPE)
                    .block();
            m.addAttribute("detail", detail);
        } catch (Exception e) {
            m.addAttribute("errorMessage", "예약 상세를 불러오지 못했습니다.");
        }
        return "admin/hotel_booking_detail";
    }

    @PostMapping("/{bookingNo}/status")
    public String updateStatus(@PathVariable("bookingNo") String bookingNo,
                               @RequestParam("bookingStatus") String bookingStatus,
                               RedirectAttributes ra) {
        try {
            wc.put()
                    .uri("/admin/{bookingNo}/status", bookingNo)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("bookingStatus", bookingStatus))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            ra.addFlashAttribute("flashMessage", "예약 상태가 변경되었습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("flashError", "상태 변경에 실패했습니다.");
        }
        return "redirect:/admin/hotel-bookings/" + bookingNo;
    }

    @PostMapping("/{bookingNo}/cancel")
    public String cancel(@PathVariable("bookingNo") String bookingNo,
                         @RequestParam(value = "cancelReason", required = false) String cancelReason,
                         RedirectAttributes ra) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("cancelReason", cancelReason == null ? "" : cancelReason);
            Map<String, Object> result = wc.post()
                    .uri("/admin/{bookingNo}/cancel", bookingNo)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(MAP_TYPE)
                    .block();
            String msg = "예약이 취소되었습니다.";
            if (result != null && result.get("hotelbedsCancelRef") != null) {
                msg += " (Hotelbeds 취소 참조: " + result.get("hotelbedsCancelRef") + ")";
            }
            ra.addFlashAttribute("flashMessage", msg);
        } catch (Exception e) {
            ra.addFlashAttribute("flashError", "예약 취소에 실패했습니다.");
        }
        return "redirect:/admin/hotel-bookings/" + bookingNo;
    }
}
