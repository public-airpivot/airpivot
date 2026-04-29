package com.adderwave.airpivot.api.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 관리자 대시보드 — 호텔/항공/KTX 오늘 신규 예약 카운트.
 * 팀원이 관리하는 Repository 를 건드리지 않기 위해 EntityManager 네이티브 쿼리로 집계한다.
 * web 모듈 AdminDashboardController 가 프록시로 호출.
 */
@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingCountsController {

    @PersistenceContext
    private EntityManager em;

    @GetMapping("/counts-today")
    @Transactional(readOnly = true)
    public Map<String, Integer> countsToday() {
        Map<String, Integer> out = new LinkedHashMap<>();
        out.put("hotel", safeCount(
                "SELECT COUNT(*) FROM hotel_booking " +
                "WHERE created_at >= CURRENT_DATE() " +
                "  AND created_at < DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY) " +
                "  AND (booking_status IS NULL OR booking_status <> '취소')"));
        out.put("air", safeCount(
                "SELECT COUNT(*) FROM air_booking " +
                "WHERE created_at >= CURRENT_DATE() " +
                "  AND created_at < DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY) " +
                "  AND (booking_status IS NULL OR booking_status <> 'CANCELLED')"));
        out.put("ktx", safeCount(
                "SELECT COUNT(*) FROM ktx_booking " +
                "WHERE bdate >= CURRENT_DATE() " +
                "  AND bdate < DATE_ADD(CURRENT_DATE(), INTERVAL 1 DAY)"));
        return out;
    }

    private int safeCount(String nativeSql) {
        try {
            Object result = em.createNativeQuery(nativeSql).getSingleResult();
            if (result instanceof Number) return ((Number) result).intValue();
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    @GetMapping("/recent-hotel")
    @Transactional(readOnly = true)
    public List<Map<String, Object>> recentHotel(@RequestParam(name = "limit", defaultValue = "3") int limit) {
        int n = Math.max(1, Math.min(20, limit));
        List<Map<String, Object>> out = new ArrayList<>();
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = em.createNativeQuery(
                    "SELECT b.booking_no, " +
                    "       COALESCE(b.guest_name_ko, b.guest_name_en, b.guest_last_name_en) AS guest_name, " +
                    "       COALESCE(h.name_ko, h.name_en) AS hotel_name, " +
                    "       b.booking_status, " +
                    "       DATE_FORMAT(b.created_at, '%Y-%m-%d') AS created_at, " +
                    "       b.hotel_code " +
                    "  FROM hotel_booking b " +
                    "  LEFT JOIN hotel_info h ON h.hotel_code = b.hotel_code " +
                    " ORDER BY b.booking_id DESC " +
                    " LIMIT " + n)
                    .getResultList();
            for (Object[] r : rows) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("bookingNo", r[0]);
                it.put("guestName", r[1]);
                it.put("hotelName", r[2]);
                it.put("status", r[3]);
                it.put("createdAt", r[4]);
                it.put("hotelCode", r[5]);
                out.add(it);
            }
        } catch (Exception ignored) {}
        return out;
    }
}
