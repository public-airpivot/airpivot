package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * user 모듈 내부 API — web 모듈의 AdminDashboardController 가 프록시로 호출한다.
 */
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService service;

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.getSummary();
    }

    @GetMapping("/trends")
    public Map<String, Object> trends(@RequestParam(name = "days", defaultValue = "7") int days) {
        int d = Math.max(1, Math.min(90, days));
        return service.getReservationTrends(d);
    }

    @GetMapping("/status-distribution")
    public Map<String, Object> statusDistribution(@RequestParam(name = "days", defaultValue = "30") int days) {
        int d = Math.max(1, Math.min(365, days));
        return service.getStatusDistribution(d);
    }

    @GetMapping("/recent-notices")
    public List<Map<String, Object>> recentNotices(@RequestParam(name = "limit", defaultValue = "5") int limit) {
        int n = Math.max(1, Math.min(20, limit));
        return service.getRecentNotices(n);
    }

    @GetMapping("/recent-feed")
    public Map<String, Object> recentFeed(@RequestParam(name = "limit", defaultValue = "3") int limit) {
        int n = Math.max(1, Math.min(20, limit));
        return service.getRecentFeed(n);
    }
}
