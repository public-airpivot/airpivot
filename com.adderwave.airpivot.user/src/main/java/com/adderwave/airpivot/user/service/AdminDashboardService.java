package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.mapper.AdminDashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * 관리자 대시보드 KPI 집계 서비스.
 * 매퍼 호출 시 DB 오류가 발생하더라도 대시보드 전체가 죽지 않도록 각 항목을
 * safeCount 로 감싸 0 으로 폴백시킨다.
 */
@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final AdminDashboardMapper mapper;

    private static final int EXPIRING_DAYS = 15;
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Map<String, Object> getSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("newReservations", safeCount(mapper::countNewReservationsToday));
        m.put("canceledReservations", safeCount(mapper::countCanceledReservations));
        m.put("expiringProducts", safeCount(() -> mapper.countExpiringProducts(EXPIRING_DAYS)));
        m.put("newMembers", safeCount(mapper::countNewMembersToday));
        m.put("unansweredQa", safeCount(mapper::countUnansweredQa));
        m.put("pendingEstimates", safeCount(mapper::countPendingEstimates));
        return m;
    }

    /**
     * 최근 N일 예약 추이. 데이터 없는 날짜는 0 으로 채워 차트가 끊기지 않게 한다.
     * 응답: { days: ["04-16", ...], newCnt: [3, ...], canceled: [0, ...] }
     */
    public Map<String, Object> getReservationTrends(int days) {
        List<String> labels = new ArrayList<>();
        List<Integer> newCnt = new ArrayList<>();
        List<Integer> canceled = new ArrayList<>();
        Map<String, Map<String, Object>> byDay = new HashMap<>();

        try {
            List<Map<String, Object>> rows = mapper.reservationTrendsDaily(days);
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    Object key = r.get("DAY");
                    if (key == null) key = r.get("day");
                    if (key != null) byDay.put(String.valueOf(key), r);
                }
            }
        } catch (Exception ignored) {}

        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            String full = d.format(DAY_FMT);
            String mmdd = full.substring(5);
            labels.add(mmdd);
            Map<String, Object> r = byDay.get(full);
            newCnt.add(toInt(r, "NEW_CNT", "new_cnt", "newCnt"));
            canceled.add(toInt(r, "CANCELED", "canceled"));
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("days", labels);
        res.put("newCnt", newCnt);
        res.put("canceled", canceled);
        return res;
    }

    /**
     * 최근 공지사항 N건. 실패 시 빈 리스트.
     */
    public List<Map<String, Object>> getRecentNotices(int limit) {
        try {
            List<Map<String, Object>> rows = mapper.recentNotices(limit);
            if (rows == null) return new ArrayList<>();
            List<Map<String, Object>> out = new ArrayList<>();
            for (Map<String, Object> r : rows) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("noticeNo", pickObj(r, "NOTICE_NO", "noticeNo"));
                item.put("title", pickObj(r, "TITLE", "title"));
                item.put("author", pickObj(r, "AUTHOR", "author"));
                item.put("regDate", pickObj(r, "REG_DATE", "regDate"));
                item.put("viewCount", toInt(r, "VIEW_COUNT", "viewCount"));
                out.add(item);
            }
            return out;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * 최근 공지/회원/문의/견적/후기 통합 피드. 각 섹션 limit 건씩.
     */
    public Map<String, Object> getRecentFeed(int limit) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("notices", getRecentNotices(limit));
        out.put("members", safeMapList(() -> {
            List<Map<String, Object>> rows = mapper.recentMembers(limit);
            List<Map<String, Object>> res = new ArrayList<>();
            if (rows != null) for (Map<String, Object> r : rows) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("id", pickObj(r, "ID", "id"));
                it.put("name", pickObj(r, "NAME", "name"));
                it.put("joinDate", pickObj(r, "JOIN_DATE", "joinDate"));
                res.add(it);
            }
            return res;
        }));
        out.put("qa", safeMapList(() -> {
            List<Map<String, Object>> rows = mapper.recentUnansweredQa(limit);
            List<Map<String, Object>> res = new ArrayList<>();
            if (rows != null) for (Map<String, Object> r : rows) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("qidx", pickObj(r, "QIDX", "qidx"));
                it.put("title", pickObj(r, "QTITLE", "qtitle"));
                it.put("writer", pickObj(r, "QWRITER", "qwriter"));
                it.put("qdate", pickObj(r, "QDATE", "qdate"));
                res.add(it);
            }
            return res;
        }));
        out.put("estimates", safeMapList(() -> {
            List<Map<String, Object>> rows = mapper.recentEstimates(limit);
            List<Map<String, Object>> res = new ArrayList<>();
            if (rows != null) for (Map<String, Object> r : rows) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("estimateNo", pickObj(r, "ESTIMATE_NO", "estimateNo"));
                it.put("customerName", pickObj(r, "CUSTOMER_NAME", "customerName"));
                it.put("travelType", pickObj(r, "TRAVEL_TYPE", "travelType"));
                it.put("status", pickObj(r, "STATUS", "status"));
                it.put("regDate", pickObj(r, "REG_DATE", "regDate"));
                res.add(it);
            }
            return res;
        }));
        out.put("packages", safeMapList(() -> {
            List<Map<String, Object>> rows = mapper.recentPackageReservations(limit);
            List<Map<String, Object>> res = new ArrayList<>();
            if (rows != null) for (Map<String, Object> r : rows) {
                Map<String, Object> it = new LinkedHashMap<>();
                it.put("reservationId", pickObj(r, "RESERVATION_ID", "reservationId"));
                it.put("reservationCode", pickObj(r, "RESERVATION_CODE", "reservationCode"));
                it.put("reserverName", pickObj(r, "RESERVER_NAME", "reserverName"));
                it.put("status", pickObj(r, "RESERVATION_STATUS", "reservationStatus"));
                it.put("productName", pickObj(r, "PRODUCT_NAME", "productName"));
                it.put("createdAt", pickObj(r, "CREATED_AT", "createdAt"));
                res.add(it);
            }
            return res;
        }));
        return out;
    }

    private List<Map<String, Object>> safeMapList(java.util.concurrent.Callable<List<Map<String, Object>>> c) {
        try {
            List<Map<String, Object>> r = c.call();
            return r != null ? r : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private Object pickObj(Map<String, Object> row, String... keys) {
        if (row == null) return null;
        for (String k : keys) {
            Object v = row.get(k);
            if (v != null) return v;
        }
        return null;
    }

    /**
     * 최근 N일 예약 상태 분포. 차트용 labels/values 배열로 변환.
     */
    public Map<String, Object> getStatusDistribution(int days) {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        try {
            List<Map<String, Object>> rows = mapper.reservationStatusDistribution(days);
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    Object label = r.get("LABEL");
                    if (label == null) label = r.get("label");
                    labels.add(label != null ? String.valueOf(label) : "기타");
                    values.add(toInt(r, "CNT", "cnt"));
                }
            }
        } catch (Exception ignored) {}
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("labels", labels);
        res.put("values", values);
        return res;
    }

    private int toInt(Map<String, Object> row, String... keys) {
        if (row == null) return 0;
        for (String k : keys) {
            Object v = row.get(k);
            if (v instanceof Number) return ((Number) v).intValue();
            if (v != null) {
                try { return Integer.parseInt(v.toString()); } catch (Exception ignored) {}
            }
        }
        return 0;
    }

    private int safeCount(IntSupplier s) {
        try {
            return s.getAsInt();
        } catch (Exception e) {
            return 0;
        }
    }
}
