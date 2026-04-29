package com.adderwave.airpivot.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 관리자 대시보드 KPI 프록시.
 * - GET /api/admin/dashboard/summary
 * - 관리자 세션(adminUser) 이 있을 때만 user 모듈 /admin/dashboard/summary 를 호출해 JSON 반환.
 * - user 모듈 호출 실패 시에도 UI 가 부서지지 않도록 0 채운 fallback 을 준다.
 */
@Controller
public class AdminDashboardController {

    @Value("${api.user-url}")
    private String apiUrl;

    @Value("${api.api-url}")
    private String apiApiUrl;

    private final RestTemplate rt = new RestTemplate();

    @GetMapping("/api/admin/dashboard/summary")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> summary(HttpSession session) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "관리자 로그인이 필요합니다."));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        // user 모듈 — 패키지 예약 + 기타 KPI (Oracle)
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> userBody = rt.getForObject(apiUrl + "/admin/dashboard/summary", Map.class);
            if (userBody != null) out.putAll(userBody);
        } catch (Exception ignored) {
            out.putAll(emptyUserSummary());
        }
        // api 모듈 — 호텔/항공/KTX 오늘 신규 (MySQL)
        int hotelNew = 0, airNew = 0, ktxNew = 0;
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> counts = rt.getForObject(apiApiUrl + "/api/admin/bookings/counts-today", Map.class);
            if (counts != null) {
                hotelNew = toInt(counts.get("hotel"));
                airNew = toInt(counts.get("air"));
                ktxNew = toInt(counts.get("ktx"));
            }
        } catch (Exception ignored) {}
        out.put("hotelReservations", hotelNew);
        out.put("airReservations", airNew);
        out.put("ktxReservations", ktxNew);
        // 통합 총합 — 패키지(기존 newReservations) + 호텔 + 항공 + KTX
        int packageNew = toInt(out.get("newReservations"));
        out.put("totalNewReservations", packageNew + hotelNew + airNew + ktxNew);
        return ResponseEntity.ok(out);
    }

    private Map<String, Object> emptyUserSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("newReservations", 0);
        m.put("canceledReservations", 0);
        m.put("expiringProducts", 0);
        m.put("newMembers", 0);
        m.put("unansweredQa", 0);
        m.put("pendingEstimates", 0);
        return m;
    }

    private int toInt(Object v) {
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) {
            try { return Integer.parseInt(v.toString()); } catch (Exception ignored) {}
        }
        return 0;
    }

    @GetMapping("/api/admin/dashboard/trends")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> trends(HttpSession session,
                                                      @RequestParam(name = "days", defaultValue = "7") int days) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "관리자 로그인이 필요합니다."));
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = rt.getForObject(apiUrl + "/admin/dashboard/trends?days=" + days, Map.class);
            if (body != null) return ResponseEntity.ok(body);
        } catch (Exception ignored) {}
        return ResponseEntity.ok(emptyTrends(days));
    }

    @GetMapping("/api/admin/dashboard/status-distribution")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> statusDistribution(HttpSession session,
                                                                  @RequestParam(name = "days", defaultValue = "30") int days) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "관리자 로그인이 필요합니다."));
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = rt.getForObject(apiUrl + "/admin/dashboard/status-distribution?days=" + days, Map.class);
            if (body != null) return ResponseEntity.ok(body);
        } catch (Exception ignored) {}
        Map<String, Object> empty = new LinkedHashMap<>();
        empty.put("labels", new ArrayList<>());
        empty.put("values", new ArrayList<>());
        return ResponseEntity.ok(empty);
    }

    @GetMapping("/api/admin/dashboard/recent-notices")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> recentNotices(HttpSession session,
                                                                    @RequestParam(name = "limit", defaultValue = "5") int limit) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body(new ArrayList<>());
        }
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> body = rt.getForObject(
                    apiUrl + "/admin/dashboard/recent-notices?limit=" + limit, List.class);
            if (body != null) return ResponseEntity.ok(body);
        } catch (Exception ignored) {}
        return ResponseEntity.ok(new ArrayList<>());
    }

    @GetMapping("/api/admin/dashboard/recent-feed")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> recentFeed(HttpSession session,
                                                          @RequestParam(name = "limit", defaultValue = "3") int limit) {
        if (session.getAttribute("adminUser") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "관리자 로그인이 필요합니다."));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        // user 모듈 — 공지/회원/문의/견적/패키지예약 (Oracle)
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = rt.getForObject(
                    apiUrl + "/admin/dashboard/recent-feed?limit=" + limit, Map.class);
            if (body != null) out.putAll(body);
        } catch (Exception ignored) {}
        out.putIfAbsent("notices", new ArrayList<>());
        out.putIfAbsent("members", new ArrayList<>());
        out.putIfAbsent("qa", new ArrayList<>());
        out.putIfAbsent("estimates", new ArrayList<>());
        out.putIfAbsent("packages", new ArrayList<>());
        // api 모듈 — 호텔 예약 최근 (MySQL)
        List<Map<String, Object>> hotels = new ArrayList<>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> body = rt.getForObject(
                    apiApiUrl + "/api/admin/bookings/recent-hotel?limit=" + limit, List.class);
            if (body != null) hotels = body;
        } catch (Exception ignored) {}
        out.put("hotels", hotels);
        return ResponseEntity.ok(out);
    }

    private Map<String, Object> emptyTrends(int days) {
        List<String> labels = new ArrayList<>();
        List<Integer> zeros = new ArrayList<>();
        int n = Math.max(1, Math.min(90, days));
        for (int i = 0; i < n; i++) { labels.add(""); zeros.add(0); }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("days", labels);
        m.put("newCnt", zeros);
        m.put("canceled", new ArrayList<>(zeros));
        return m;
    }
}
