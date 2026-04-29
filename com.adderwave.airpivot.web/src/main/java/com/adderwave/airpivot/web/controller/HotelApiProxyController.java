package com.adderwave.airpivot.web.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 호텔 API 프록시 — Vue SPA와 관리자 화면이 api 모듈(14580)을 직접 호출하지 않고
 * web 모듈(8080)을 경유하도록 하여 세션 기반 인증을 적용합니다.
 */
@RestController
@RequestMapping("/api/hotel")
public class HotelApiProxyController {

    private static final String INTERNAL_HEADER = "X-Airpivot-Hotel-Proxy-Key";
    private static final String BOOKING_ACCESS_SESSION_KEY = "hotelBookingAccessNos";

    @Value("${api.api-url}")
    private String apiUrl;

    @Value("${hotel.proxy.key}")
    private String hotelProxyKey;

    private WebClient wc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    void init() {
        this.wc = WebClient.builder()
                .baseUrl(apiUrl + "/api/hotel")
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                        .build())
                .build();
    }

    @RequestMapping(value = "/admin/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<String> adminProxy(HttpServletRequest request, HttpSession session,
                                             @RequestBody(required = false) String body) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body("{\"error\":\"관리자 로그인이 필요합니다.\"}");
        }
        return proxy(request, body);
    }

    @RequestMapping(value = "/booking/admin/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<String> bookingAdminProxy(HttpServletRequest request, HttpSession session,
                                                    @RequestBody(required = false) String body) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body("{\"error\":\"관리자 로그인이 필요합니다.\"}");
        }
        return proxy(request, body);
    }

    @GetMapping("/booking/realtime-mode")
    public ResponseEntity<String> getRealtimeMode() {
        return request(HttpMethod.GET, "/booking/realtime-mode", null);
    }

    @PostMapping("/booking")
    public ResponseEntity<String> createBooking(HttpSession session, @RequestBody String body) {
        Map<String, Object> payload;
        try {
            payload = body != null && !body.isBlank()
                    ? objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {})
                    : new LinkedHashMap<>();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"message\":\"예약 요청이 올바르지 않습니다.\"}");
        }

        String memberId = resolveLoginMemberId(session);
        if (memberId != null) {
            payload.put("memberId", memberId);
        }

        try {
            ResponseEntity<String> response = request(HttpMethod.POST, "/booking", objectMapper.writeValueAsString(payload));
            rememberBookingAccess(session, response);
            return response;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"message\":\"예약 서비스에 연결할 수 없습니다. 잠시 후 다시 시도해주세요.\"}");
        }
    }

    @GetMapping("/booking/{bookingNo}")
    public ResponseEntity<String> getBooking(@PathVariable("bookingNo") String bookingNo, HttpSession session) {
        ResponseEntity<String> response = request(HttpMethod.GET, "/booking/" + bookingNo, null);
        if (!response.getStatusCode().is2xxSuccessful()) {
            return response;
        }
        if (!canAccessBooking(session, response.getBody())) {
            return ResponseEntity.status(403).body("{\"message\":\"예약 정보를 조회할 권한이 없습니다.\"}");
        }
        return response;
    }

    @PostMapping("/booking/lookup")
    public ResponseEntity<String> lookupBooking(HttpSession session, @RequestBody String body) {
        ResponseEntity<String> response = request(HttpMethod.POST, "/booking/lookup", body);
        rememberBookingAccess(session, response);
        return response;
    }

    @PostMapping("/booking/find-guest")
    public ResponseEntity<String> findGuestBookings(HttpSession session, @RequestBody String body) {
        ResponseEntity<String> response = request(HttpMethod.POST, "/booking/find-guest", body);
        rememberBookingAccessList(session, response);
        return response;
    }

    @DeleteMapping("/booking/{bookingNo}")
    public ResponseEntity<String> cancelBooking(@PathVariable("bookingNo") String bookingNo, HttpSession session) {
        ResponseEntity<String> detailResponse = request(HttpMethod.GET, "/booking/" + bookingNo, null);
        if (!detailResponse.getStatusCode().is2xxSuccessful()) {
            return detailResponse;
        }
        if (!canAccessBooking(session, detailResponse.getBody())) {
            return ResponseEntity.status(403).body("{\"message\":\"예약을 취소할 권한이 없습니다.\"}");
        }
        return request(HttpMethod.DELETE, "/booking/" + bookingNo, null);
    }

    @GetMapping("/booking/my")
    public ResponseEntity<?> myBookings(HttpSession session) {
        String memberId = resolveLoginMemberId(session);
        if (memberId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "로그인이 필요합니다."));
        }
        return request(HttpMethod.GET, "/booking", Map.of("memberId", List.of(memberId)), null);
    }

    @RequestMapping(value = {"", "/search", "/search/options", "/cities/top", "/display/sections",
            "/display/main-sections",
            "/{code}", "/{code}/rooms", "/{code}/nearby", "/cards"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<String> publicProxy(HttpServletRequest request,
                                              @RequestBody(required = false) String body) {
        return proxy(request, body);
    }

    private ResponseEntity<String> proxy(HttpServletRequest request, String body) {
        String path = request.getRequestURI().replaceFirst("/api/hotel", "");
        Map<String, List<String>> queryParams = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> queryParams.put(key, List.of(values)));
        return request(HttpMethod.valueOf(request.getMethod()), path, queryParams, body);
    }

    private ResponseEntity<String> request(HttpMethod httpMethod, String uri, String body) {
        return request(httpMethod, uri, Map.of(), body);
    }

    private ResponseEntity<String> request(HttpMethod httpMethod, String path, Map<String, List<String>> queryParams, String body) {
        WebClient.RequestBodySpec spec = wc.method(httpMethod)
                .uri(builder -> {
                    var uriBuilder = builder.path(path);
                    queryParams.forEach((key, values) -> {
                        if (values == null) {
                            return;
                        }
                        values.stream()
                                .filter(value -> value != null && !value.isBlank())
                                .forEach(value -> uriBuilder.queryParam(key, value));
                    });
                    return uriBuilder.build();
                })
                .header(INTERNAL_HEADER, hotelProxyKey);

        Mono<ResponseEntity<String>> response;
        if (body != null && !body.isEmpty() && (httpMethod == HttpMethod.POST || httpMethod == HttpMethod.PUT)) {
            response = spec.contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class));
        } else {
            response = spec.exchangeToMono(clientResponse -> clientResponse.toEntity(String.class));
        }

        ResponseEntity<String> upstream = response.block();
        if (upstream == null) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("{\"error\":\"업스트림 응답 없음\"}");
        }
        // 업스트림의 Transfer-Encoding / Content-Length 헤더를 그대로 복사하면 Spring MVC 가 body 를
        // String 으로 재직렬화하는 과정에서 chunked 프레이밍이 깨진다(0x7b not hex digit 오류).
        // 필요한 Content-Type 만 유지하고 프로토콜 프레이밍 헤더는 제거해 Spring 이 새로 붙이게 둔다.
        return ResponseEntity.status(upstream.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(upstream.getBody());
    }

    private String resolveLoginMemberId(HttpSession session) {
        Object member = session.getAttribute("loginMember");
        if (!(member instanceof Map)) {
            return null;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> memberMap = (Map<String, Object>) member;
        Object id = memberMap.get("id");
        return id != null ? String.valueOf(id) : null;
    }

    private boolean canAccessBooking(HttpSession session, String responseBody) {
        if (session.getAttribute("adminUser") != null) {
            return true;
        }

        try {
            Map<String, Object> detail = objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {});

            String loginMemberId = resolveLoginMemberId(session);
            Object bookingMemberId = detail.get("memberId");
            if (loginMemberId != null && bookingMemberId != null && loginMemberId.equals(String.valueOf(bookingMemberId))) {
                return true;
            }

            Object bookingNo = detail.get("bookingNo");
            return bookingNo != null && getBookingAccessNos(session).contains(String.valueOf(bookingNo));
        } catch (Exception e) {
            return false;
        }
    }

    private void rememberBookingAccess(HttpSession session, ResponseEntity<String> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return;
        }

        try {
            Map<String, Object> result = objectMapper.readValue(response.getBody(), new TypeReference<Map<String, Object>>() {});
            Object bookingNo = result.get("bookingNo");

            if (bookingNo != null) {
                Set<String> accessNos = getBookingAccessNos(session);
                accessNos.add(String.valueOf(bookingNo));
                session.setAttribute(BOOKING_ACCESS_SESSION_KEY, accessNos);
            }
        } catch (Exception ignored) {
        }
    }

    private void rememberBookingAccessList(HttpSession session, ResponseEntity<String> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return;
        }

        try {
            List<Map<String, Object>> list = objectMapper.readValue(
                    response.getBody(),
                    new TypeReference<List<Map<String, Object>>>() {});

            Set<String> accessNos = getBookingAccessNos(session);
            boolean added = false;
            for (Map<String, Object> item : list) {
                Object bookingNo = item.get("bookingNo");
                if (bookingNo != null) {
                    accessNos.add(String.valueOf(bookingNo));
                    added = true;
                }
            }
            if (added) {
                session.setAttribute(BOOKING_ACCESS_SESSION_KEY, accessNos);
            }
        } catch (Exception ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private Set<String> getBookingAccessNos(HttpSession session) {
        Object value = session.getAttribute(BOOKING_ACCESS_SESSION_KEY);
        if (value instanceof Set) {
            return (Set<String>) value;
        }
        return new LinkedHashSet<>();
    }
}
