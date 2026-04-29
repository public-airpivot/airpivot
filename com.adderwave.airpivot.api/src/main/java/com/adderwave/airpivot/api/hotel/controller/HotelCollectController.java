package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.security.HotelInternalRequestGuard;
import com.adderwave.airpivot.api.hotel.service.HotelApiCounterService;
import com.adderwave.airpivot.api.hotel.service.HotelCollectService;
import com.adderwave.airpivot.api.hotel.service.HotelImportService;
import com.adderwave.airpivot.api.hotel.service.HotelImageDownloadService;
import com.adderwave.airpivot.api.hotel.service.TaskProgressHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel/admin/collect")
@RequiredArgsConstructor
public class HotelCollectController {

    private final HotelCollectService collectService;
    private final HotelApiCounterService apiCounter;
    private final HotelImportService importService;
    private final HotelImageDownloadService imageDownloadService;
    private final TaskProgressHolder progressHolder;
    private final HotelInternalRequestGuard internalRequestGuard;

    private void validateInternalRequest(String proxyKey) {
        internalRequestGuard.validate(proxyKey);
    }

    // 도시 목록 (계층구조)
    @GetMapping("/destinations")
    public Map<String, Object> getDestinations(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return collectService.getDestinationsHierarchy();
    }

    // 수집 실행
    @PostMapping("/search")
    public Map<String, Object> collectData(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @RequestParam("destination") String destination,
            @RequestParam("checkIn") String checkIn,
            @RequestParam("checkOut") String checkOut,
            @RequestParam(name = "adults", defaultValue = "2") int adults,
            @RequestParam(name = "maxDetails", defaultValue = "49") int maxDetails) {
        validateInternalRequest(proxyKey);
        return collectService.collectData(destination, checkIn, checkOut, adults, maxDetails);
    }

    // 캐시 목록
    @GetMapping("/cache")
    public List<String> getCacheList(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return collectService.getCacheFileList();
    }

    // 캐시 파일 내용
    @GetMapping("/cache/{fileName}")
    public String getCacheContent(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("fileName") String fileName) {
        validateInternalRequest(proxyKey);
        String content = collectService.getCacheFileContent(fileName);
        return content != null ? content : "파일을 찾을 수 없습니다.";
    }

    // 캐시 파일 삭제
    @DeleteMapping("/cache/{fileName}")
    public String deleteCacheFile(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("fileName") String fileName) {
        validateInternalRequest(proxyKey);
        return collectService.deleteCacheFile(fileName) ? "deleted" : "failed";
    }

    // API 카운터 조회
    @GetMapping("/counter")
    public Map<String, Object> getApiCounter(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return Map.of(
            "count", apiCounter.getCount(),
            "remaining", apiCounter.getRemaining(),
            "limit", apiCounter.getLimit(),
            "date", apiCounter.getDate()
        );
    }

    // 수집 현황 통계
    @GetMapping("/stats")
    public List<Map<String, Object>> getCollectionStats(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return collectService.getCollectionStats();
    }

    // 캐시 호텔 미리보기 (JSON에서 기본정보 + CDN 이미지 URL 추출)
    @GetMapping("/preview/{hotelCode}")
    public Map<String, Object> previewCachedHotel(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("hotelCode") int hotelCode) {
        validateInternalRequest(proxyKey);
        return collectService.previewCachedHotel(hotelCode);
    }

    // 캐시 호텔 목록 (도시별 그룹핑, 기본정보 포함)
    @GetMapping("/cache-hotels")
    public Map<String, Object> getCachedHotels(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return collectService.getCachedHotelsGrouped();
    }

    // JSON → DB 전체 import
    @PostMapping("/import")
    public Map<String, Object> importAllHotels(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return importService.importHotels();
    }

    // 가격 업데이트 (search_*.json → cost_price)
    @PostMapping("/import-prices")
    public Map<String, Object> importPrices(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return importService.importPrices();
    }

    // JSON → DB 단일 호텔 import
    @PostMapping("/import/{hotelCode}")
    public Map<String, Object> importSingleHotel(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("hotelCode") int hotelCode) {
        validateInternalRequest(proxyKey);
        return collectService.importSingleHotelFromCache(hotelCode);
    }

    // 이미지 다운로드 (전체)
    @PostMapping("/download-images")
    public Map<String, Object> downloadAllImages(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey) {
        validateInternalRequest(proxyKey);
        return imageDownloadService.downloadImages();
    }

    // 이미지 다운로드 (특정 호텔)
    @PostMapping("/download-images/{hotelCode}")
    public Map<String, Object> downloadHotelImages(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("hotelCode") int hotelCode) {
        validateInternalRequest(proxyKey);
        return imageDownloadService.downloadImagesByHotelCode(hotelCode);
    }

    // 진행 상태 조회 (import / download)
    @GetMapping("/progress/{taskId}")
    public Map<String, Object> getProgress(
            @RequestHeader(HotelInternalRequestGuard.HEADER_NAME) String proxyKey,
            @PathVariable("taskId") String taskId) {
        validateInternalRequest(proxyKey);
        return progressHolder.get(taskId);
    }
}
