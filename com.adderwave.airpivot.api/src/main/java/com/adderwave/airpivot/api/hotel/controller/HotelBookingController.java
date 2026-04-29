package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.security.HotelInternalRequestGuard;
import com.adderwave.airpivot.api.hotel.service.HotelAdminService;
import com.adderwave.airpivot.api.hotel.service.HotelBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel/booking")
@RequiredArgsConstructor
public class HotelBookingController {

    private final HotelBookingService bookingService;
    private final HotelAdminService adminService;
    private final HotelInternalRequestGuard internalRequestGuard;

    private void validateInternalRequest(String proxyKey) {
        internalRequestGuard.validate(proxyKey);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        String msg = e.getMessage() != null ? e.getMessage() : "요청이 올바르지 않습니다.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", msg));
    }

    @GetMapping
    public List<Map<String, Object>> getBookingsByMember(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @RequestParam("memberId") String memberId) {
        validateInternalRequest(proxyKey);
        return bookingService.getBookingsByMemberId(memberId);
    }

    @PostMapping
    public Map<String, Object> createBooking(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                             @RequestBody Map<String, Object> request) {
        validateInternalRequest(proxyKey);
        return bookingService.createBooking(request);
    }

    @GetMapping("/{bookingNo}")
    public Map<String, Object> getBooking(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                          @PathVariable("bookingNo") String bookingNo) {
        validateInternalRequest(proxyKey);
        return bookingService.getBookingDetail(bookingNo);
    }

    @PostMapping("/lookup")
    public Map<String, Object> lookup(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                      @RequestBody Map<String, Object> request) {
        validateInternalRequest(proxyKey);
        String bookingNo = (String) request.get("bookingNo");
        String guestPhone = (String) request.get("guestPhone");
        return bookingService.lookupBooking(bookingNo, guestPhone);
    }

    @DeleteMapping("/{bookingNo}")
    public Map<String, Object> cancel(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                      @PathVariable("bookingNo") String bookingNo) {
        validateInternalRequest(proxyKey);
        return bookingService.cancelBooking(bookingNo);
    }

    @PostMapping("/find-guest")
    public List<Map<String, Object>> findGuestBookings(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                                       @RequestBody Map<String, Object> request) {
        validateInternalRequest(proxyKey);
        String guestName = (String) request.get("guestName");
        String guestPhone = (String) request.get("guestPhone");
        String guestEmail = (String) request.get("guestEmail");
        return bookingService.findGuestBookings(guestName, guestPhone, guestEmail);
    }

    /**
     * 실시간 모드 상태 (사용자 화면에서 비회원 차단 안내용 — 내부 헤더로만 보호, admin 세션 불필요)
     */
    @GetMapping("/realtime-mode")
    public Map<String, Object> getRealtimeMode(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getRealtimeModeStatus();
    }

    // ============================================================
    // 관리자 — 호텔 예약 관리
    // ============================================================

    @GetMapping("/admin/list")
    public Map<String, Object> adminList(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                         @RequestParam(value = "searchType", required = false) String searchType,
                                         @RequestParam(value = "keyword", required = false) String keyword,
                                         @RequestParam(value = "status", required = false) String status,
                                         @RequestParam(value = "memberType", required = false) String memberType,
                                         @RequestParam(value = "checkInFrom", required = false) String checkInFrom,
                                         @RequestParam(value = "checkInTo", required = false) String checkInTo,
                                         @RequestParam(value = "page", defaultValue = "1") int page,
                                         @RequestParam(value = "size", defaultValue = "10") int size) {
        validateInternalRequest(proxyKey);
        LocalDate from = (checkInFrom == null || checkInFrom.isBlank()) ? null : LocalDate.parse(checkInFrom);
        LocalDate to = (checkInTo == null || checkInTo.isBlank()) ? null : LocalDate.parse(checkInTo);
        return bookingService.adminSearch(searchType, keyword, status, memberType, from, to, page, size);
    }

    @GetMapping("/admin/stats")
    public Map<String, Object> adminStats(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return bookingService.adminStats();
    }

    @GetMapping("/admin/{bookingNo}")
    public Map<String, Object> adminGet(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                        @PathVariable("bookingNo") String bookingNo) {
        validateInternalRequest(proxyKey);
        return bookingService.getBookingDetail(bookingNo);
    }

    @PutMapping("/admin/{bookingNo}/status")
    public Map<String, Object> adminUpdateStatus(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                                 @PathVariable("bookingNo") String bookingNo,
                                                 @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        String newStatus = (String) body.get("bookingStatus");
        return bookingService.updateStatusByAdmin(bookingNo, newStatus);
    }

    @PostMapping("/admin/{bookingNo}/cancel")
    public Map<String, Object> adminCancel(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                           @PathVariable("bookingNo") String bookingNo,
                                           @RequestBody(required = false) Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        String cancelReason = body == null ? null : (String) body.get("cancelReason");
        return bookingService.cancelBookingByAdmin(bookingNo, cancelReason);
    }
}
