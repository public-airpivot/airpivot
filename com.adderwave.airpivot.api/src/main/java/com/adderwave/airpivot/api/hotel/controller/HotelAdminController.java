package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.security.HotelInternalRequestGuard;
import com.adderwave.airpivot.api.hotel.service.HotelAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel/admin")
@RequiredArgsConstructor
public class HotelAdminController {

    private final HotelAdminService adminService;
    private final HotelInternalRequestGuard internalRequestGuard;

    private void validateInternalRequest(String proxyKey) {
        internalRequestGuard.validate(proxyKey);
    }

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @RequestParam(value = "countryCode", required = false) String countryCode,
            @RequestParam(value = "destinationCode", required = false) String destinationCode,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "searchField", required = false, defaultValue = "all") String searchField,
            @RequestParam(value = "rateFilter", required = false, defaultValue = "all") String rateFilter,
            @RequestParam(value = "starRating", required = false) Integer starRating,
            @RequestParam(value = "accommodationTag", required = false) String accommodationTag,
            @RequestParam(value = "breakfastFilter", required = false) String breakfastFilter,
            @RequestParam(value = "activeFilter", required = false) String activeFilter,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "sortDir", required = false) String sortDir,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        validateInternalRequest(proxyKey);
        return adminService.getHotelList(countryCode, destinationCode, search, searchField,
                rateFilter, starRating, accommodationTag, breakfastFilter, activeFilter,
                sortBy, sortDir, page, size);
    }

    @GetMapping("/{hotelCode}")
    public Map<String, Object> detail(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                      @PathVariable("hotelCode") int hotelCode) {
        validateInternalRequest(proxyKey);
        return adminService.getHotelDetail(hotelCode);
    }

    @GetMapping("/regions")
    public Map<String, Object> regions(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getRegions();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getStats();
    }

    @PutMapping("/{hotelCode}/rate")
    public Object updateRate(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                             @PathVariable("hotelCode") int hotelCode, @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        BigDecimal profitRate = new BigDecimal(body.get("profitRate").toString());
        return adminService.updateProfitRate(hotelCode, profitRate);
    }

    @PutMapping("/batch-rate")
    public Map<String, Object> batchRate(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                         @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        String countryCode = (String) body.get("countryCode");
        Integer starRating = body.get("starRating") != null ? Integer.parseInt(body.get("starRating").toString()) : null;
        BigDecimal profitRate = new BigDecimal(body.get("profitRate").toString());
        return adminService.batchUpdateRate(countryCode, starRating, profitRate);
    }

    @GetMapping("/exchange-rate")
    public Map<String, Object> getExchangeRate(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return Map.of("rate", adminService.getCurrentExchangeRate());
    }

    @PutMapping("/exchange-rate")
    public Map<String, Object> updateExchangeRate(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                                  @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        BigDecimal rate = new BigDecimal(body.get("rate").toString());
        return adminService.updateExchangeRate(rate);
    }

    @PostMapping("/fix-image-paths")
    public Map<String, Object> fixImagePaths(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.fixImagePaths();
    }

    @DeleteMapping("/cleanup-broken-images")
    public Map<String, Object> cleanupBrokenImages(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.cleanupBrokenImages();
    }

    @PutMapping("/{hotelCode}/thumbnail")
    public Map<String, Object> updateThumbnail(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                               @PathVariable("hotelCode") int hotelCode, @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        adminService.updateThumbnail(hotelCode, (String) body.get("thumbnail"));
        return Map.of("updated", hotelCode);
    }

    @PostMapping("/reset-availability")
    public Map<String, Object> resetAvailability(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.resetAvailability();
    }

    @PutMapping("/{hotelCode}/edit")
    public Object editHotel(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                            @PathVariable("hotelCode") int hotelCode, @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        String nameKo = (String) body.get("nameKo");
        String descriptionKo = (String) body.get("descriptionKo");
        String notesKo = (String) body.get("notesKo");
        BigDecimal profitRate = body.get("profitRate") != null ? new BigDecimal(body.get("profitRate").toString()) : null;
        return adminService.updateHotelEdit(hotelCode, nameKo, descriptionKo, notesKo, profitRate);
    }

    // ======== 실시간 모드 ========

    @GetMapping("/realtime-mode")
    public Map<String, Object> getRealtimeMode(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getRealtimeModeStatus();
    }

    @PutMapping("/realtime-mode")
    public Map<String, Object> setRealtimeMode(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                               @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        boolean mode = Boolean.parseBoolean(body.get("realtimeMode").toString());
        adminService.setRealtimeMode(mode);
        return adminService.getRealtimeModeStatus();
    }

    // ======== 원가 최신화 ========

    @GetMapping("/refresh-cost/cities")
    public List<Map<String, Object>> getCitiesForRefresh(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getCitiesForRefresh();
    }

    @PostMapping("/refresh-cost")
    public Map<String, Object> refreshCost(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                           @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        @SuppressWarnings("unchecked")
        List<String> destinationCodes = (List<String>) body.get("destinationCodes");
        return adminService.startRefreshCostPrices(destinationCodes);
    }

    @GetMapping("/refresh-cost/progress")
    public Map<String, Object> refreshProgress(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.getRefreshProgress();
    }

    @PostMapping("/refresh-cost/apply")
    public Map<String, Object> applyRateAdjustments(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                                     @RequestBody Map<String, Object> body) {
        validateInternalRequest(proxyKey);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> adjustments = (List<Map<String, Object>>) body.get("adjustments");
        return adminService.applyRateAdjustments(adjustments);
    }

    @PutMapping("/{hotelCode}/toggle-active")
    public Map<String, Object> toggleActive(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
                                            @PathVariable("hotelCode") int hotelCode) {
        validateInternalRequest(proxyKey);
        return adminService.toggleActive(hotelCode);
    }

    @PostMapping("/batch-activate")
    public Map<String, Object> batchActivate(@RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return adminService.batchActivate();
    }
}
