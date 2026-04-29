package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import com.adderwave.airpivot.api.hotel.entity.*;
import com.adderwave.airpivot.api.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelAdminService {

    private final HotelInfoRepository hotelInfoRepo;
    private final HotelImageRepository hotelImageRepo;
    private final HotelFacilityRepository hotelFacilityRepo;
    private final HotelInterestPointRepository hotelInterestPointRepo;
    private final HotelTerminalRepository hotelTerminalRepo;
    private final HotelRoomRepository hotelRoomRepo;
    private final HotelRoomFacilityRepository hotelRoomFacilityRepo;
    private final HotelExchangeRateRepository exchangeRateRepo;
    private final RegionMapping regionMapping;
    private final HotelCollectService collectService;
    private final HotelApiCounterService apiCounter;

    private volatile boolean realtimeMode = false;

    // 원가 최신화 진행률 추적
    private volatile int refreshTotal = 0;
    private volatile int refreshCurrent = 0;
    private volatile String refreshStatus = "idle"; // idle, running, done, error
    private volatile List<Map<String, Object>> refreshChanges = new ArrayList<>();

    /**
     * 호텔 목록 (필터 + 페이지네이션)
     */
    public Map<String, Object> getHotelList(String countryCode, String destinationCode, String search, String searchField,
                                               String rateFilter, Integer starRating, String accommodationTag,
                                               String breakfastFilter, String activeFilter,
                                               String sortBy, String sortDir, int page, int size) {
        List<HotelInfo> all = hotelInfoRepo.findAll(Sort.by("hotelCode"));

        // 필터링
        List<HotelInfo> filtered = all.stream()
                .filter(h -> countryCode == null || countryCode.isEmpty() || countryCode.equals(h.getCountryCode()))
                .filter(h -> destinationCode == null || destinationCode.isEmpty() || destinationCode.equals(h.getDestinationCode()))
                .filter(h -> {
                    if (search == null || search.isEmpty()) return true;
                    String s = search.toLowerCase();
                    if ("name".equals(searchField)) return (h.getNameEn() != null && h.getNameEn().toLowerCase().contains(s)) || (h.getNameKo() != null && h.getNameKo().contains(search));
                    if ("code".equals(searchField)) return String.valueOf(h.getHotelCode()).contains(search);
                    if ("chain".equals(searchField)) return h.getChainName() != null && h.getChainName().toLowerCase().contains(s);
                    if ("address".equals(searchField)) return h.getAddress() != null && h.getAddress().toLowerCase().contains(s);
                    // all
                    return (h.getNameEn() != null && h.getNameEn().toLowerCase().contains(s)) ||
                           (h.getNameKo() != null && h.getNameKo().contains(search)) ||
                           String.valueOf(h.getHotelCode()).contains(search) ||
                           (h.getChainName() != null && h.getChainName().toLowerCase().contains(s)) ||
                           (h.getAddress() != null && h.getAddress().toLowerCase().contains(s));
                })
                .filter(h -> {
                    if ("applied".equals(rateFilter)) return h.getProfitRate() != null && h.getProfitRate().compareTo(BigDecimal.ZERO) > 0;
                    if ("notApplied".equals(rateFilter)) return h.getProfitRate() == null || h.getProfitRate().compareTo(BigDecimal.ZERO) == 0;
                    return true;
                })
                .filter(h -> {
                    if (starRating == null) return true;
                    if (starRating == 2) return h.getStarRating() != null && h.getStarRating() <= 2;
                    return starRating.equals(h.getStarRating());
                })
                .filter(h -> accommodationTag == null || accommodationTag.isEmpty() || accommodationTag.equals(h.getAccommodationTag()))
                .filter(h -> {
                    if ("yes".equals(breakfastFilter)) return Boolean.TRUE.equals(h.getHasBreakfast());
                    if ("no".equals(breakfastFilter)) return !Boolean.TRUE.equals(h.getHasBreakfast());
                    return true;
                })
                .filter(h -> {
                    if ("yes".equals(activeFilter)) return Boolean.TRUE.equals(h.getIsActive());
                    if ("no".equals(activeFilter)) return !Boolean.TRUE.equals(h.getIsActive());
                    return true;
                })
                .collect(Collectors.toList());

        // 정렬 (화이트리스트 필드만 허용, null은 방향 무관 항상 뒤로)
        boolean desc = "desc".equalsIgnoreCase(sortDir);
        Comparator<HotelInfo> comparator = buildHotelComparator(sortBy, desc);
        if (comparator != null) filtered.sort(comparator);

        int total = filtered.size();
        int start = page * size;
        int end = Math.min(start + size, total);
        List<HotelInfo> paged = start < total ? filtered.subList(start, end) : Collections.emptyList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", paged);
        result.put("totalElements", total);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        result.put("currentPage", page);
        result.put("size", size);
        return result;
    }

    private <T extends Comparable<T>> Comparator<HotelInfo> fieldComparator(
            java.util.function.Function<HotelInfo, T> getter, boolean desc) {
        Comparator<T> order = desc
                ? Comparator.nullsLast(Comparator.reverseOrder())
                : Comparator.nullsLast(Comparator.naturalOrder());
        return Comparator.comparing(getter, order);
    }

    private Comparator<HotelInfo> buildHotelComparator(String sortBy, boolean desc) {
        if (sortBy == null || sortBy.isEmpty()) return null;
        switch (sortBy) {
            case "countryCode":      return fieldComparator(HotelInfo::getCountryCode, desc);
            case "destinationName":  return fieldComparator(HotelInfo::getDestinationName, desc);
            case "hotelCode":        return fieldComparator(HotelInfo::getHotelCode, desc);
            case "nameKo":           return HotelSortUtils.hotelDisplayNameComparator(desc);
            case "accommodationTag": return fieldComparator(HotelInfo::getAccommodationTag, desc);
            case "starRating":       return fieldComparator(HotelInfo::getStarRating, desc);
            case "hasBreakfast":     return fieldComparator(HotelInfo::getHasBreakfast, desc);
            case "costPrice":        return fieldComparator(HotelInfo::getCostPrice, desc);
            case "salePrice":        return fieldComparator(HotelInfo::getSalePrice, desc);
            case "profitRate":       return fieldComparator(HotelInfo::getProfitRate, desc);
            case "isActive":         return fieldComparator(HotelInfo::getIsActive, desc);
            default: return null;
        }
    }

    /**
     * 호텔 상세
     */
    public Map<String, Object> getHotelDetail(int hotelCode) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + hotelCode));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("info", info);
        result.put("images", hotelImageRepo.findByHotelCodeOrderByVisualOrder(hotelCode));
        result.put("facilities", hotelFacilityRepo.findByHotelCode(hotelCode));
        result.put("interestPoints", hotelInterestPointRepo.findByHotelCodeOrderByDistance(hotelCode));
        result.put("terminals", hotelTerminalRepo.findByHotelCode(hotelCode));
        result.put("rooms", hotelRoomRepo.findByHotelCode(hotelCode));
        result.put("exchangeRate", getCurrentExchangeRate());
        return result;
    }

    /**
     * 대권역 + 국가 정보
     */
    public Map<String, Object> getRegions() {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> regions = new ArrayList<>();

        for (String region : regionMapping.getRegionOrder()) {
            Map<String, Object> regionData = new LinkedHashMap<>();
            regionData.put("name", region);
            List<String> countryCodes = regionMapping.getCountriesByRegion(region);

            List<Map<String, Object>> countries = new ArrayList<>();
            for (String code : countryCodes) {
                long count = hotelInfoRepo.countByCountryCode(code);
                if (count > 0) {
                    Map<String, Object> country = new LinkedHashMap<>();
                    country.put("code", code);
                    country.put("nameKo", regionMapping.getCountryNameKo(code));
                    country.put("hotelCount", count);
                    countries.add(country);
                }
            }
            regionData.put("countries", countries);
            regionData.put("totalHotels", countries.stream().mapToLong(c -> (Long) c.get("hotelCount")).sum());
            regions.add(regionData);
        }

        result.put("regions", regions);
        return result;
    }

    /**
     * 객실 잔여 수 랜덤 재배정 (약 절반 매진)
     */
    @Transactional
    public Map<String, Object> resetAvailability() {
        List<HotelRoom> allRooms = hotelRoomRepo.findAll();
        int total = 0, soldOut = 0;
        java.util.Random rand = new java.util.Random();
        for (HotelRoom room : allRooms) {
            // 약 50% 확률로 매진(0), 나머지는 1~5
            if (rand.nextBoolean()) {
                room.setAvailableRooms(0);
                soldOut++;
            } else {
                room.setAvailableRooms(rand.nextInt(5) + 1);
            }
            total++;
        }
        hotelRoomRepo.saveAll(allRooms);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("soldOut", soldOut);
        result.put("available", total - soldOut);
        return result;
    }

    /**
     * 통계
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalHotels", hotelInfoRepo.count());
        stats.put("activeHotels", hotelInfoRepo.countActive());

        List<String> countryCodes = hotelInfoRepo.findDistinctCountryCodes();
        Map<String, Long> byCountry = new LinkedHashMap<>();
        for (String code : countryCodes) {
            byCountry.put(code + " " + regionMapping.getCountryNameKo(code), hotelInfoRepo.countByCountryCode(code));
        }
        stats.put("byCountry", byCountry);
        stats.put("exchangeRate", getCurrentExchangeRate());
        return stats;
    }

    /**
     * 수익률 수정
     */
    @Transactional
    public HotelInfo updateProfitRate(int hotelCode, BigDecimal profitRate) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + hotelCode));

        info.setProfitRate(profitRate);
        recalculateSalePrice(info);
        return hotelInfoRepo.save(info);
    }

    /**
     * 마진율 일괄 적용
     */
    @Transactional
    public Map<String, Object> batchUpdateRate(String countryCode, Integer starRating, BigDecimal profitRate) {
        List<HotelInfo> all = hotelInfoRepo.findAll();
        int updated = 0;

        for (HotelInfo info : all) {
            boolean match = true;
            if (countryCode != null && !countryCode.isEmpty() && !countryCode.equals(info.getCountryCode())) match = false;
            if (starRating != null && !starRating.equals(info.getStarRating())) match = false;

            if (match) {
                info.setProfitRate(profitRate);
                recalculateSalePrice(info);
                hotelInfoRepo.save(info);
                updated++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("updated", updated);
        result.put("profitRate", profitRate);
        return result;
    }

    /**
     * 환율 조회
     */
    public BigDecimal getCurrentExchangeRate() {
        return exchangeRateRepo.findByCurrencyFromAndCurrencyTo("EUR", "KRW")
                .map(HotelExchangeRate::getRate)
                .orElse(new BigDecimal("1450.00"));
    }

    /**
     * 환율 수정 → 전체 판매가 재계산
     */
    @Transactional
    public Map<String, Object> updateExchangeRate(BigDecimal rate) {
        HotelExchangeRate er = exchangeRateRepo.findByCurrencyFromAndCurrencyTo("EUR", "KRW")
                .orElse(HotelExchangeRate.builder().currencyFrom("EUR").currencyTo("KRW").build());
        er.setRate(rate);
        exchangeRateRepo.save(er);

        // 수익률이 설정된 모든 호텔의 판매가 재계산
        List<HotelInfo> hotels = hotelInfoRepo.findAll();
        int recalculated = 0;
        for (HotelInfo info : hotels) {
            if (info.getProfitRate() != null && info.getProfitRate().compareTo(BigDecimal.ZERO) > 0) {
                recalculateSalePrice(info);
                hotelInfoRepo.save(info);
                recalculated++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rate", rate);
        result.put("recalculated", recalculated);
        return result;
    }

    /**
     * 호텔 정보 수정 (한글명, 한글설명, 메모)
     */
    /**
     * 전체 호텔 이미지 경로를 웹 접근 가능한 상대경로로 변환 + 썸네일 로컬화
     */
    @Transactional
    public Map<String, Object> fixImagePaths() {
        List<HotelImage> allImages = hotelImageRepo.findAll();
        int fixed = 0;
        for (HotelImage img : allImages) {
            if (img.getImagePath() != null && img.getImagePath().contains("D:")) {
                // D:/airpivot/uploads/hotel/... → /uploads/hotel/...
                String webPath = img.getImagePath().replace("D:/airpivot/uploads", "/uploads").replace("D:\\airpivot\\uploads", "/uploads");
                img.setImagePath(webPath);
                fixed++;
            }
        }
        hotelImageRepo.saveAll(allImages);

        // 썸네일도 로컬 GEN 이미지로 교체
        int thumbFixed = 0;
        List<HotelInfo> hotels = hotelInfoRepo.findAll();
        for (HotelInfo h : hotels) {
            if (h.getThumbnail() != null && h.getThumbnail().startsWith("http")) {
                // 로컬 GEN 이미지 찾기
                List<HotelImage> gens = hotelImageRepo.findByHotelCodeAndImageTypeOrderByVisualOrder(h.getHotelCode(), "GEN");
                if (!gens.isEmpty() && gens.get(0).getImagePath() != null) {
                    String localPath = gens.get(0).getImagePath();
                    if (localPath.contains("D:")) localPath = localPath.replace("D:/airpivot/uploads", "/uploads");
                    h.setThumbnail(localPath);
                    hotelInfoRepo.save(h);
                    thumbFixed++;
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("imagePathsFixed", fixed);
        result.put("thumbnailsFixed", thumbFixed);
        return result;
    }

    @Transactional
    public Map<String, Object> cleanupBrokenImages() {
        List<HotelImage> broken = hotelImageRepo.findByImagePathIsNull();
        int count = broken.size();
        hotelImageRepo.deleteAll(broken);
        return Map.of("deleted", count);
    }

    @Transactional
    public void updateThumbnail(int hotelCode, String thumbnail) {
        hotelInfoRepo.findByHotelCode(hotelCode).ifPresent(h -> {
            h.setThumbnail(thumbnail);
            hotelInfoRepo.save(h);
        });
    }

    @Transactional
    public HotelInfo updateHotelEdit(int hotelCode, String nameKo, String descriptionKo, String notesKo, BigDecimal profitRate) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + hotelCode));

        if (nameKo != null) info.setNameKo(nameKo);
        if (descriptionKo != null) info.setDescriptionKo(descriptionKo);
        if (notesKo != null) info.setNotesKo(notesKo);
        if (profitRate != null) {
            info.setProfitRate(profitRate);
            recalculateSalePrice(info);
        }
        return hotelInfoRepo.save(info);
    }

    /**
     * 판매가 재계산: cost_price × exchange_rate × (1 + profit_rate/100), 10원 단위 절삭
     */
    private void recalculateSalePrice(HotelInfo info) {
        BigDecimal cost = info.getCostPrice();
        BigDecimal rate = info.getProfitRate();
        BigDecimal exchangeRate = getCurrentExchangeRate();

        if (cost != null && rate != null && rate.compareTo(BigDecimal.ZERO) > 0 && cost.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal multiplier = BigDecimal.ONE.add(rate.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            BigDecimal salePrice = cost.multiply(exchangeRate).multiply(multiplier);
            // 10원 단위 절삭
            salePrice = salePrice.divide(new BigDecimal("10"), 0, RoundingMode.DOWN).multiply(new BigDecimal("10"));
            info.setSalePrice(salePrice);
            info.setIsActive(true);
        } else {
            info.setSalePrice(BigDecimal.ZERO);
            info.setIsActive(false);
        }
    }

    // ======== 노출 토글 ========

    @Transactional
    public Map<String, Object> toggleActive(int hotelCode) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + hotelCode));
        boolean newState = !Boolean.TRUE.equals(info.getIsActive());
        info.setIsActive(newState);
        hotelInfoRepo.save(info);
        return Map.of("hotelCode", hotelCode, "isActive", newState);
    }

    @Transactional
    public Map<String, Object> batchActivate() {
        List<HotelInfo> all = hotelInfoRepo.findAll();
        int activated = 0;
        for (HotelInfo info : all) {
            if (!Boolean.TRUE.equals(info.getIsActive())) {
                info.setIsActive(true);
                hotelInfoRepo.save(info);
                activated++;
            }
        }
        return Map.of("activated", activated, "total", all.size());
    }

    // ======== 실시간 모드 토글 ========

    public boolean isRealtimeMode() { return realtimeMode; }
    public void setRealtimeMode(boolean mode) { realtimeMode = mode; }

    public Map<String, Object> getRealtimeModeStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("realtimeMode", realtimeMode);
        result.put("apiCount", apiCounter.getCount());
        result.put("apiRemaining", apiCounter.getRemaining());
        result.put("apiLimit", apiCounter.getLimit());
        result.put("apiDate", apiCounter.getDate());
        return result;
    }

    // ======== 원가 최신화 ========

    /**
     * 원가 최신화 진행률 조회
     */
    public Map<String, Object> getRefreshProgress() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", refreshStatus);
        result.put("current", refreshCurrent);
        result.put("total", refreshTotal);
        result.put("percent", refreshTotal > 0 ? (int)(refreshCurrent * 100.0 / refreshTotal) : 0);
        if ("done".equals(refreshStatus)) {
            result.put("changes", refreshChanges);
            result.put("totalUpdated", refreshChanges.size());
            result.put("apiRemaining", apiCounter.getRemaining());
        }
        return result;
    }

    /**
     * 원가 최신화 비동기 시작
     */
    public Map<String, Object> startRefreshCostPrices(List<String> destinationCodes) {
        if ("running".equals(refreshStatus)) {
            return Map.of("error", "이미 진행 중입니다");
        }

        // 대상 호텔 수 계산
        List<HotelInfo> allHotels = hotelInfoRepo.findAll();
        long targetCount = allHotels.stream()
                .filter(h -> destinationCodes.contains(h.getDestinationCode()))
                .count();

        refreshTotal = (int) targetCount;
        refreshCurrent = 0;
        refreshStatus = "running";
        refreshChanges = new ArrayList<>();

        // 백그라운드 스레드에서 실행
        new Thread(() -> {
            try {
                executeRefreshCostPrices(destinationCodes);
                refreshStatus = "done";
            } catch (Exception e) {
                refreshStatus = "error";
                System.err.println("[ERROR] 원가 최신화 실패: " + e.getMessage());
            }
        }).start();

        return Map.of("started", true, "total", refreshTotal);
    }

    /**
     * 원가 최신화 실행 (백그라운드)
     */
    private void executeRefreshCostPrices(List<String> destinationCodes) {
        BigDecimal exchangeRate = getCurrentExchangeRate();
        String checkIn = java.time.LocalDate.now().plusDays(1).toString();
        String checkOut = java.time.LocalDate.now().plusDays(3).toString();

        for (String destCode : destinationCodes) {
            if (!apiCounter.hasRemaining()) break;

            List<Map<String, Object>> searchResults = collectService.searchHotels(destCode, checkIn, checkOut, 2);

            for (Map<String, Object> sr : searchResults) {
                int hotelCode = (int) sr.get("code");
                String minPriceStr = sr.get("minPrice") != null ? sr.get("minPrice").toString() : null;

                refreshCurrent++;

                if (minPriceStr == null || "N\\A".equals(minPriceStr) || "N/A".equals(minPriceStr)) continue;

                BigDecimal newCost;
                try { newCost = new BigDecimal(minPriceStr); }
                catch (NumberFormatException e) { continue; }

                Optional<HotelInfo> opt = hotelInfoRepo.findByHotelCode(hotelCode);
                if (opt.isEmpty()) continue;

                HotelInfo info = opt.get();
                BigDecimal oldCost = info.getCostPrice();
                if (oldCost != null && oldCost.compareTo(newCost) == 0) continue;

                Map<String, Object> change = new LinkedHashMap<>();
                change.put("hotelCode", hotelCode);
                change.put("nameEn", info.getNameEn());
                change.put("nameKo", info.getNameKo());
                change.put("destinationName", info.getDestinationName());
                change.put("oldCostEur", oldCost);
                change.put("newCostEur", newCost);
                change.put("profitRate", info.getProfitRate());

                BigDecimal oldSale = info.getSalePrice();
                BigDecimal oldProfit = oldSale != null && oldCost != null
                        ? oldSale.subtract(oldCost.multiply(exchangeRate))
                        : BigDecimal.ZERO;
                change.put("oldSaleKrw", oldSale);
                change.put("oldProfitKrw", oldProfit);
                change.put("exchangeRate", exchangeRate);

                info.setCostPrice(newCost);
                info.setCostUpdatedAt(java.time.LocalDateTime.now());
                recalculateSalePrice(info);
                hotelInfoRepo.save(info);

                change.put("newSaleKrw", info.getSalePrice());
                refreshChanges.add(change);
            }
        }
    }

    /**
     * 아코디언에서 수익률 재조정 일괄 적용
     */
    @Transactional
    public Map<String, Object> applyRateAdjustments(List<Map<String, Object>> adjustments) {
        int applied = 0;
        for (Map<String, Object> adj : adjustments) {
            int hotelCode = Integer.parseInt(adj.get("hotelCode").toString());
            BigDecimal newRate = new BigDecimal(adj.get("profitRate").toString());
            Optional<HotelInfo> opt = hotelInfoRepo.findByHotelCode(hotelCode);
            if (opt.isPresent()) {
                HotelInfo info = opt.get();
                info.setProfitRate(newRate);
                recalculateSalePrice(info);
                hotelInfoRepo.save(info);
                applied++;
            }
        }
        return Map.of("applied", applied);
    }

    /**
     * 도시 목록 + 호텔 수 (원가 최신화 도시 선택용)
     */
    public List<Map<String, Object>> getCitiesForRefresh() {
        List<HotelInfo> all = hotelInfoRepo.findAll();
        Map<String, Map<String, Object>> cityMap = new LinkedHashMap<>();
        for (HotelInfo h : all) {
            String code = h.getDestinationCode();
            if (code == null) continue;
            cityMap.computeIfAbsent(code, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("destinationCode", code);
                m.put("destinationName", h.getDestinationName());
                m.put("countryCode", h.getCountryCode());
                m.put("hotelCount", 0);
                return m;
            });
            cityMap.get(code).put("hotelCount", (int) cityMap.get(code).get("hotelCount") + 1);
        }
        return new ArrayList<>(cityMap.values());
    }
}
