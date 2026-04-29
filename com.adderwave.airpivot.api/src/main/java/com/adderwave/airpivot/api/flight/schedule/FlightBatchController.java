package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flight/batch")
@RequiredArgsConstructor
public class FlightBatchController {

    private final KacFlightService kacSyncService;
    private final IiacFlightService iiacSyncService;

    /**
     * 1. KAC 국내선 원클릭 전체 수집
     * - 기존 schDate 방식도 호환
     * - 신규 startDate + monthsAhead 방식 지원
     */
    @GetMapping("/kac/domestic/all")
    public ResponseEntity<String> syncAllDomestic(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "schDate", required = false) String schDate,
            @RequestParam(value = "monthsAhead", defaultValue = "12") int monthsAhead
    ) {
        String[][] domesticRoutes = {
            {"GMP", "CJU"}, {"PUS", "CJU"}, {"CJJ", "CJU"}, {"TAE", "CJU"}, {"KWJ", "CJU"},
            {"CJU", "GMP"}, {"CJU", "PUS"}, {"CJU", "CJJ"}, {"CJU", "TAE"}, {"CJU", "KWJ"},
            {"GMP", "PUS"}, {"PUS", "GMP"},
            {"GMP", "USN"}, {"USN", "GMP"}
        };

        LocalDate windowStart = resolveStartDate(startDate, schDate);
        LocalDate windowEnd = resolveWindowEnd(windowStart, monthsAhead);

        int successCount = 0;
        int savedCount = 0;

        for (String[] route : domesticRoutes) {
            String dep = route[0];
            String arr = route[1];

            try {
                savedCount += kacSyncService.syncDomesticFlightsWindow(windowStart, windowEnd, dep, arr);
                successCount++;
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println(dep + "->" + arr + " 수집 실패: " + e.getMessage());
            }
        }

        return ResponseEntity.ok(
                "[KAC] 국내선 " + successCount + "개 핵심 노선 적재 완료! "
                        + "(저장건수=" + savedCount + ", 범위=" + windowStart + " ~ " + windowEnd + ")"
        );
    }

    /**
     * 2. KAC 국제선 원클릭 전체 수집
     * - 기존 schDate 방식도 호환
     * - 신규 startDate + monthsAhead 방식 지원
     */
    @GetMapping("/kac/international/all")
    public ResponseEntity<String> syncAllKacInternational(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "schDate", required = false) String schDate,
            @RequestParam(value = "monthsAhead", defaultValue = "12") int monthsAhead
    ) {
        String[][] internationalRoutes = {
            {"GMP", "HND"}, {"HND", "GMP"},
            {"GMP", "KIX"}, {"KIX", "GMP"},
            {"GMP", "TSA"}, {"TSA", "GMP"},
            {"GMP", "PEK"}, {"PEK", "GMP"},
            {"PUS", "FUK"}, {"FUK", "PUS"},
            {"PUS", "KIX"}, {"KIX", "PUS"},
            {"PUS", "NRT"}, {"NRT", "PUS"}
        };

        LocalDate windowStart = resolveStartDate(startDate, schDate);
        LocalDate windowEnd = resolveWindowEnd(windowStart, monthsAhead);

        int successCount = 0;
        int savedCount = 0;

        for (String[] route : internationalRoutes) {
            String dep = route[0];
            String arr = route[1];

            try {
                savedCount += kacSyncService.syncInternationalFlightsWindow(windowStart, windowEnd, dep, arr);
                successCount++;
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println(dep + "->" + arr + " 국제선 수집 실패: " + e.getMessage());
            }
        }

        return ResponseEntity.ok(
                "[KAC] 국제선 " + successCount + "개 핵심 노선 적재 완료! "
                        + "(저장건수=" + savedCount + ", 범위=" + windowStart + " ~ " + windowEnd + ")"
        );
    }

    /**
     * 3. IIAC 인천공항 원클릭 전체 수집 (출발/도착 모두)
     * - 기존 코드 그대로 유지
     */
    @GetMapping("/iiac/all")
    public ResponseEntity<String> syncAllIiac() {
        try {
            iiacSyncService.syncDepartures();
            Thread.sleep(1000);
            iiacSyncService.syncArrivals();
            return ResponseEntity.ok("[IIAC] 인천공항 출발/도착편 전체 뻥튀기 적재 완료! (콘솔 확인)");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("IIAC 수집 실패: " + e.getMessage());
        }
    }

    /**
     * 4. 대한민국 모든 항공편 원클릭 수집 버튼
     * - KAC는 기간 기반으로 변경
     * - IIAC는 기존 그대로 유지
     */
    @GetMapping("/master/sync-everything")
    public ResponseEntity<String> syncEverything(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "schDate", required = false) String schDate,
            @RequestParam(value = "monthsAhead", defaultValue = "12") int monthsAhead
    ) {
        LocalDate windowStart = resolveStartDate(startDate, schDate);
        LocalDate windowEnd = resolveWindowEnd(windowStart, monthsAhead);

        System.out.println("====== 🚀 전 세계 항공 스케줄 마스터 동기화 시작 ======");

        String[][] domesticRoutes = {
            {"GMP", "CJU"}, {"PUS", "CJU"}, {"CJJ", "CJU"}, {"TAE", "CJU"}, {"KWJ", "CJU"},
            {"CJU", "GMP"}, {"CJU", "PUS"}, {"CJU", "CJJ"}, {"CJU", "TAE"}, {"CJU", "KWJ"},
            {"GMP", "PUS"}, {"PUS", "GMP"},
            {"GMP", "USN"}, {"USN", "GMP"}
        };

        String[][] internationalRoutes = {
            {"GMP", "HND"}, {"HND", "GMP"},
            {"GMP", "KIX"}, {"KIX", "GMP"},
            {"GMP", "TSA"}, {"TSA", "GMP"},
            {"GMP", "PEK"}, {"PEK", "GMP"},
            {"PUS", "FUK"}, {"FUK", "PUS"},
            {"PUS", "KIX"}, {"KIX", "PUS"},
            {"PUS", "NRT"}, {"NRT", "PUS"}
        };

        int domesticSuccessCount = 0;
        int domesticSavedCount = 0;
        int internationalSuccessCount = 0;
        int internationalSavedCount = 0;

        for (String[] route : domesticRoutes) {
            String dep = route[0];
            String arr = route[1];

            try {
                domesticSavedCount += kacSyncService.syncDomesticFlightsWindow(windowStart, windowEnd, dep, arr);
                domesticSuccessCount++;
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println("[MASTER][국내선] " + dep + "->" + arr + " 수집 실패: " + e.getMessage());
            }
        }

        for (String[] route : internationalRoutes) {
            String dep = route[0];
            String arr = route[1];

            try {
                internationalSavedCount += kacSyncService.syncInternationalFlightsWindow(windowStart, windowEnd, dep, arr);
                internationalSuccessCount++;
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println("[MASTER][국제선] " + dep + "->" + arr + " 수집 실패: " + e.getMessage());
            }
        }

        // IIAC는 기존 로직 그대로
        syncAllIiac();

        System.out.println("====== ✅ 전 세계 항공 스케줄 마스터 동기화 완료 ======");

        return ResponseEntity.ok(
                "대한민국 모든 항공 스케줄(KAC+IIAC) 마스터 적재가 완료되었습니다! "
                        + "[KAC 국내선: " + domesticSuccessCount + "개 노선 / 저장건수=" + domesticSavedCount + "] "
                        + "[KAC 국제선: " + internationalSuccessCount + "개 노선 / 저장건수=" + internationalSavedCount + "] "
                        + "[범위: " + windowStart + " ~ " + windowEnd + "]"
        );
    }

    /**
     * startDate 우선
     * 없으면 기존 schDate(yyyyMMdd) 사용
     * 둘 다 없으면 오늘 날짜 사용
     */
    private LocalDate resolveStartDate(String startDate, String schDate) {
        if (startDate != null && !startDate.isBlank()) {
            return LocalDate.parse(startDate); // yyyy-MM-dd
        }

        if (schDate != null && !schDate.isBlank()) {
            if (schDate.length() == 8) {
                return LocalDate.of(
                        Integer.parseInt(schDate.substring(0, 4)),
                        Integer.parseInt(schDate.substring(4, 6)),
                        Integer.parseInt(schDate.substring(6, 8))
                );
            }
        }

        return LocalDate.now();
    }

    /**
     * startDate부터 monthsAhead개월 범위를 잡음
     */
    private LocalDate resolveWindowEnd(LocalDate startDate, int monthsAhead) {
        if (monthsAhead < 1) {
            monthsAhead = 1;
        }
        return startDate.plusMonths(monthsAhead).minusDays(1);
    }
}