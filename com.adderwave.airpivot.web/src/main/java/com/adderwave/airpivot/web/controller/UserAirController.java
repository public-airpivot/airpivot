package com.adderwave.airpivot.web.controller;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserAirController {

    private final WebClient webClient = WebClient.create("http://localhost:14580");

    @GetMapping("/air")
    public String air() {
        return "user/air";
    }
    
    @GetMapping("/user/hotel/detail/{code}")
    public String userHotelDetail() {
        return "user/hotel_app";
    }

    @GetMapping("/results")
    public String searchFlightList(
            @RequestParam(value = "tripType", required = false, defaultValue = "one_way") String tripType,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "departDate", required = false) String departDate,
            @RequestParam(value = "returnDate", required = false) String returnDate,
            @RequestParam("departure") String departure,
            @RequestParam("arrival") String arrival,
            @RequestParam(value = "adult", defaultValue = "1") int adult,
            @RequestParam(value = "child", defaultValue = "0") int child,
            @RequestParam(value = "infant", defaultValue = "0") int infant,
            Model model
    ) {
        String effectiveDepartDate = (departDate != null && !departDate.isBlank()) ? departDate : date;

        if (effectiveDepartDate == null || effectiveDepartDate.isBlank()) {
            throw new IllegalArgumentException("출발일이 없습니다.");
        }

        List<FlightResponseDto> outboundFlights = fetchFlights(effectiveDepartDate, departure, arrival);
        List<FlightResponseDto> inboundFlights = Collections.emptyList();

        if ("round_trip".equals(tripType)) {
            if (returnDate != null && !returnDate.isBlank()) {
                inboundFlights = fetchFlights(returnDate, arrival, departure);
            }
        }

        model.addAttribute("tripType", tripType);
        model.addAttribute("outboundFlights", outboundFlights);
        model.addAttribute("inboundFlights", inboundFlights);
        model.addAttribute("flights", outboundFlights);

        model.addAttribute("adultCnt", adult);
        model.addAttribute("childCnt", child);
        model.addAttribute("infantCnt", infant);

        model.addAttribute("searchDate", effectiveDepartDate);
        model.addAttribute("departDate", effectiveDepartDate);
        model.addAttribute("returnDate", returnDate);

        model.addAttribute("dep", departure);
        model.addAttribute("arr", arrival);

        return "user/air_list";
    }

    @GetMapping("/air/reserve")
    public String reservePage(@RequestParam("bookingCode") String bookingCode, Model model,  HttpSession session) {
        model.addAttribute("bookingCode", bookingCode);
        
        model.addAttribute("sessionMemberId", resolveSessionMemberId(session));
        model.addAttribute("sessionBookerName", resolveSessionBookerName(session));
        model.addAttribute("sessionBookerPhone", resolveSessionBookerPhone(session));
        model.addAttribute("sessionBookerEmail", resolveSessionBookerEmail(session));
        
        
        return "user/air_reserve";
    }

    @GetMapping("/air/payment")
    public String paymentPage(@RequestParam("bookingCode") String bookingCode, Model model) {
        model.addAttribute("bookingCode", bookingCode);
        return "user/air_payment";
    }

    @GetMapping("/air/complete")
    public String completePage(@RequestParam("bookingCode") String bookingCode, Model model) {
        model.addAttribute("bookingCode", bookingCode);
        return "user/air_complete";
    }

    private List<FlightResponseDto> fetchFlights(String date, String departure, String arrival) {
        List<FlightResponseDto> result = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/flights")
                        .queryParam("date", date)
                        .queryParam("departure", departure)
                        .queryParam("arrival", arrival)
                        .build())
                .retrieve()
                .bodyToFlux(FlightResponseDto.class)
                .collectList()
                .block();

        return result == null ? Collections.emptyList() : result;
    }

    @ResponseBody
    @GetMapping("/flight-airports/departures/grouped")
    public ResponseEntity<List<AirportGroupDto>> getGroupedDepartureAirports() {
        List<AirportGroupDto> groups = webClient.get()
                .uri("/flight-airports/departures/grouped")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AirportGroupDto>>() {})
                .block();

        return ResponseEntity.ok(groups == null ? Collections.emptyList() : groups);
    }

    @ResponseBody
    @GetMapping("/flight-airports/arrivals/grouped")
    public ResponseEntity<List<AirportGroupDto>> getGroupedArrivalAirports(
            @RequestParam("dep") String dep
    ) {
        List<AirportGroupDto> groups = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/flight-airports/arrivals/grouped")
                        .queryParam("dep", dep)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<AirportGroupDto>>() {})
                .block();

        return ResponseEntity.ok(groups == null ? Collections.emptyList() : groups);
    }

    @ResponseBody
    @PostMapping("/air-bookings/hold")
    public ResponseEntity<AirBookingHoldResponse> holdAirBooking(
            @RequestBody AirBookingHoldRequest request,
            HttpSession session
    ) {
        String sessionMemberId = resolveSessionMemberId(session);

        if (sessionMemberId != null && !sessionMemberId.isBlank()) {
            request.setMemberId(sessionMemberId);
        } else {
            request.setMemberId("비회원");
        }

        AirBookingHoldResponse response = webClient.post()
                .uri("/air-bookings/hold")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AirBookingHoldResponse.class)
                .block();

        return ResponseEntity.ok(response);
    }

    @ResponseBody
    @GetMapping("/air-bookings/{bookingCode}")
    public ResponseEntity<AirBookingDetailResponse> getBookingDetail(
            @PathVariable("bookingCode") String bookingCode
    ) {
        AirBookingDetailResponse response = webClient.get()
                .uri("/air-bookings/{bookingCode}", bookingCode)
                .retrieve()
                .bodyToMono(AirBookingDetailResponse.class)
                .block();

        return ResponseEntity.ok(response);
    }

    @ResponseBody
    @PutMapping("/air-bookings/{bookingCode}/reserve-info")
    public ResponseEntity<String> saveReserveInfo(
            @PathVariable("bookingCode") String bookingCode,
            @RequestBody AirBookingReserveInfoRequest request
    ) {
        String response = webClient.put()
                .uri("/air-bookings/{bookingCode}/reserve-info", bookingCode)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return ResponseEntity.ok(response == null ? "예약 정보 저장 완료" : response);
    }

    @ResponseBody
    @PostMapping("/air-bookings/{bookingCode}/confirm")
    public ResponseEntity<String> confirmBooking(
            @PathVariable("bookingCode") String bookingCode
    ) {
        String response = webClient.post()
                .uri("/air-bookings/{bookingCode}/confirm", bookingCode)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return ResponseEntity.ok(response == null ? "예약 확정 완료" : response);
    }
    
    private String resolveSessionMemberId(HttpSession session) {
        String direct = firstNonBlank(
                stringAttr(session, "memberId"),
                stringAttr(session, "userId"),
                stringAttr(session, "loginId")
        );
        if (direct != null) {
            return direct;
        }

        Object loginMember = session.getAttribute("loginMember");
        return firstNonBlank(
                readProperty(loginMember, "memberId"),
                readProperty(loginMember, "userId"),
                readProperty(loginMember, "loginId"),
                readProperty(loginMember, "id")
        );
    }

    private String resolveSessionBookerName(HttpSession session) {
        String direct = firstNonBlank(
                stringAttr(session, "name"),
                stringAttr(session, "memberName"),
                stringAttr(session, "userName")
        );
        if (direct != null) {
            return direct;
        }

        Object loginMember = session.getAttribute("loginMember");
        return firstNonBlank(
                readProperty(loginMember, "name"),
                readProperty(loginMember, "memberName"),
                readProperty(loginMember, "userName")
        );
    }

    private String resolveSessionBookerPhone(HttpSession session) {
        String direct = firstNonBlank(
                stringAttr(session, "phone"),
                stringAttr(session, "hp"),
                stringAttr(session, "mobile")
        );
        if (direct != null) {
            return direct;
        }

        Object loginMember = session.getAttribute("loginMember");
        return firstNonBlank(
                readProperty(loginMember, "phone"),
                readProperty(loginMember, "hp"),
                readProperty(loginMember, "mobile"),
                readProperty(loginMember, "tel")
        );
    }

    private String resolveSessionBookerEmail(HttpSession session) {
        String direct = firstNonBlank(
                stringAttr(session, "email"),
                stringAttr(session, "memberEmail")
        );
        if (direct != null) {
            return direct;
        }

        Object loginMember = session.getAttribute("loginMember");
        return firstNonBlank(
                readProperty(loginMember, "email"),
                readProperty(loginMember, "memberEmail")
        );
    }

    private String stringAttr(HttpSession session, String key) {
        Object value = session.getAttribute(key);
        return value == null ? null : String.valueOf(value).trim();
    }

    private String readProperty(Object target, String propertyName) {
        if (target == null) {
            return null;
        }

        try {
            if (target instanceof java.util.Map<?, ?> map) {
                Object value = map.get(propertyName);
                return value == null ? null : String.valueOf(value).trim();
            }

            String getterName = "get" + Character.toUpperCase(propertyName.charAt(0)) + propertyName.substring(1);
            Method method = target.getClass().getMethod(getterName);
            Object value = method.invoke(target);
            return value == null ? null : String.valueOf(value).trim();
        } catch (Exception e) {
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
    
    
}
