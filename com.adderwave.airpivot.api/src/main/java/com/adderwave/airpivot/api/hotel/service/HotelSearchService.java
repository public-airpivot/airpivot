package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import com.adderwave.airpivot.api.hotel.entity.*;
import com.adderwave.airpivot.api.hotel.entity.HotelFacility;
import com.adderwave.airpivot.api.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelSearchService {

    private final HotelInfoRepository hotelInfoRepo;
    private final HotelImageRepository hotelImageRepo;
    private final HotelFacilityRepository hotelFacilityRepo;
    private final HotelInterestPointRepository hotelInterestPointRepo;
    private final HotelTerminalRepository hotelTerminalRepo;
    private final HotelRoomRepository hotelRoomRepo;
    private final HotelRoomFacilityRepository hotelRoomFacilityRepo;
    private final HotelExchangeRateRepository exchangeRateRepo;
    private final RegionMapping regionMapping;
    private final HotelAdminService adminService;
    private final HotelCollectService collectService;

    /**
     * 호텔 검색 (사용자용, is_active만)
     */
    public Map<String, Object> search(String countryCode, String destinationCode, String starRating,
                                       String priceRange, Boolean hasBreakfast, String accommodationTag,
                                       String segment, Boolean chainOnly, String sort, int page, int size) {
        List<HotelInfo> all = getSearchVisibleHotels();

        // 테마/시설 필터용: 검색 옵션에서 노출하는 segmentsCsv와 시설 설명을 모두 매칭
        Map<Integer, Set<String>> facilityMap = null;
        Map<Integer, Set<String>> segmentMap = null;
        if (segment != null && !segment.isEmpty()) {
            facilityMap = new HashMap<>();
            segmentMap = new HashMap<>();
            List<HotelFacility> allFacilities = hotelFacilityRepo.findAll();
            for (HotelFacility f : allFacilities) {
                if (f.getDescription() != null && !Boolean.FALSE.equals(f.getYesOrNo())) {
                    facilityMap.computeIfAbsent(f.getHotelCode(), k -> new HashSet<>())
                            .add(f.getDescription().toLowerCase());
                }
            }
            for (HotelInfo hotel : all) {
                if (hotel.getSegmentsCsv() == null || hotel.getSegmentsCsv().isBlank()) {
                    continue;
                }
                Set<String> tags = Arrays.stream(hotel.getSegmentsCsv().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toLowerCase)
                        .collect(Collectors.toCollection(LinkedHashSet::new));
                if (!tags.isEmpty()) {
                    segmentMap.put(hotel.getHotelCode(), tags);
                }
            }
        }

        // 필터
        if (countryCode != null && !countryCode.isEmpty())
            all = all.stream().filter(h -> countryCode.equals(h.getCountryCode())).collect(Collectors.toList());
        if (destinationCode != null && !destinationCode.isEmpty())
            all = all.stream().filter(h -> destinationCode.equals(h.getDestinationCode())).collect(Collectors.toList());
        if (starRating != null && !starRating.isEmpty()) {
            Set<Integer> wantedStars = Arrays.stream(starRating.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Integer::parseInt)
                    .collect(Collectors.toSet());
            if (!wantedStars.isEmpty()) {
                all = all.stream().filter(h -> h.getStarRating() != null && wantedStars.contains(h.getStarRating())).collect(Collectors.toList());
            }
        }
        if (hasBreakfast != null && hasBreakfast)
            all = all.stream().filter(h -> Boolean.TRUE.equals(h.getHasBreakfast())).collect(Collectors.toList());
        if (accommodationTag != null && !accommodationTag.isEmpty())
            all = all.stream().filter(h -> accommodationTag.equals(h.getAccommodationTag())).collect(Collectors.toList());
        if (segment != null && !segment.isEmpty() && facilityMap != null && segmentMap != null) {
            String[] segs = segment.split(",");
            final Map<Integer, Set<String>> fMap = facilityMap;
            final Map<Integer, Set<String>> sMap = segmentMap;
            all = all.stream().filter(h -> {
                Set<String> descs = fMap.get(h.getHotelCode());
                Set<String> tags = sMap.get(h.getHotelCode());
                for (String s : segs) {
                    String keyword = s.trim().toLowerCase();
                    boolean inTags = tags != null && tags.stream().anyMatch(tag -> tag.equals(keyword) || tag.contains(keyword));
                    boolean inFacilities = descs != null && descs.stream().anyMatch(d -> d.contains(keyword));
                    boolean found = inTags || inFacilities;
                    if (!found) return false;
                }
                return true;
            }).collect(Collectors.toList());
        }
        if (chainOnly != null && chainOnly)
            all = all.stream().filter(h -> h.getChainCode() != null && !h.getChainCode().isEmpty()).collect(Collectors.toList());

        // 가격 필터 적용 직전, 히스토그램용 전체 가격 스냅샷 보관
        // (가격 필터만 제외하고 나머지 필터가 적용된 결과의 분포)
        List<BigDecimal> priceSnapshot = all.stream()
                .map(HotelInfo::getSalePrice)
                .filter(p -> p != null && p.signum() > 0)
                .collect(Collectors.toList());

        if (priceRange != null && !priceRange.isEmpty()) all = filterByPriceRange(all, priceRange);

        // 정렬
        if ("priceLow".equals(sort)) all.sort(Comparator.comparing(HotelInfo::getSalePrice));
        else if ("priceHigh".equals(sort)) all.sort(Comparator.comparing(HotelInfo::getSalePrice).reversed());
        else if ("starHigh".equals(sort)) all.sort(Comparator.comparing(h -> h.getStarRating() != null ? h.getStarRating() : 0, Comparator.reverseOrder()));
        else if ("name".equals(sort)) all.sort(HotelSortUtils.hotelDisplayNameComparator(false));
        else all.sort(Comparator.comparing(h -> h.getRanking() != null ? h.getRanking() : 999)); // 추천순 default

        int total = all.size();
        int start = page * size;
        int end = Math.min(start + size, total);
        List<HotelInfo> paged = start < total ? all.subList(start, end) : Collections.emptyList();

        // 카드용 데이터로 변환
        List<Map<String, Object>> cards = paged.stream().map(this::toCard).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", cards);
        result.put("totalElements", total);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        result.put("currentPage", page);
        result.put("allSalePrices", priceSnapshot);
        return result;
    }

    /**
     * 도시별 ranking 1위 호텔 (메인 하단용)
     */
    public List<Map<String, Object>> getCityTopHotels() {
        List<HotelInfo> active = getSearchVisibleHotels();

        Map<String, HotelInfo> byDest = new LinkedHashMap<>();
        active.stream()
                .sorted(Comparator.comparing(h -> h.getRanking() != null ? h.getRanking() : 999))
                .forEach(h -> byDest.putIfAbsent(h.getDestinationCode(), h));

        return byDest.values().stream().map(this::toCard).collect(Collectors.toList());
    }

    /**
     * 호텔 상세 (사용자용)
     */
    public Map<String, Object> getDetail(int hotelCode) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + hotelCode));

        BigDecimal exRate = getExchangeRate();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("info", info);
        result.put("images", hotelImageRepo.findByHotelCodeOrderByVisualOrder(hotelCode));
        result.put("facilities", hotelFacilityRepo.findByHotelCode(hotelCode));
        result.put("interestPoints", hotelInterestPointRepo.findByHotelCodeOrderByDistance(hotelCode));
        result.put("terminals", hotelTerminalRepo.findByHotelCode(hotelCode));
        result.put("rooms", hotelRoomRepo.findByHotelCode(hotelCode));
        result.put("exchangeRate", exRate);
        result.put("countryNameKo", regionMapping.getCountryNameKo(info.getCountryCode()));
        return result;
    }

    /**
     * 객실 목록 + 가격 (실시간 모드 분기 포함)
     */
    public Map<String, Object> getRooms(int hotelCode) {
        if (adminService.isRealtimeMode()) {
            return getRoomsLive(hotelCode);
        }
        return getRoomsFromDb(hotelCode);
    }

    private Map<String, Object> getRoomsFromDb(int hotelCode) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
        List<HotelRoom> rooms = hotelRoomRepo.findByHotelCode(hotelCode);
        BigDecimal exRate = getExchangeRate();
        BigDecimal profitRate = info.getProfitRate() != null ? info.getProfitRate() : BigDecimal.ZERO;

        List<Map<String, Object>> roomData = rooms.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("room", r);
            m.put("facilities", hotelRoomFacilityRepo.findByHotelCodeAndRoomCode(hotelCode, r.getRoomCode()));

            BigDecimal basePrice = r.getBaseNetPrice();
            if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) == 0) {
                basePrice = info.getCostPrice();
            }
            if (basePrice != null && basePrice.compareTo(BigDecimal.ZERO) > 0 && profitRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal multiplier = BigDecimal.ONE.add(profitRate.divide(new BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP));
                BigDecimal salePrice = basePrice.multiply(exRate).multiply(multiplier);
                salePrice = salePrice.divide(new BigDecimal("10"), 0, java.math.RoundingMode.DOWN).multiply(new BigDecimal("10"));
                m.put("salePrice", salePrice);
            } else {
                m.put("salePrice", null);
            }
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rooms", roomData);
        result.put("exchangeRate", exRate);
        result.put("liveMode", false);
        return result;
    }

    private Map<String, Object> getRoomsLive(int hotelCode) {
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
        BigDecimal exRate = getExchangeRate();
        BigDecimal profitRate = info.getProfitRate() != null ? info.getProfitRate() : BigDecimal.ZERO;

        String checkIn = java.time.LocalDate.now().plusDays(1).toString();
        String checkOut = java.time.LocalDate.now().plusDays(3).toString();

        Map<String, Object> liveData = collectService.searchHotelLive(hotelCode, checkIn, checkOut, 2);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> liveRooms = (List<Map<String, Object>>) liveData.get("rooms");

        if (liveRooms == null || liveRooms.isEmpty()) {
            // API 실패 시 DB 폴백
            Map<String, Object> fallback = getRoomsFromDb(hotelCode);
            fallback.put("liveMode", false);
            fallback.put("liveFallback", true);
            return fallback;
        }

        // DB 객실 정보와 매칭하여 기존 포맷으로 변환
        List<HotelRoom> dbRooms = hotelRoomRepo.findByHotelCode(hotelCode);
        Map<String, HotelRoom> dbRoomMap = dbRooms.stream()
                .collect(Collectors.toMap(HotelRoom::getRoomCode, r -> r, (a, b) -> a));

        List<Map<String, Object>> roomData = new ArrayList<>();
        for (Map<String, Object> liveRoom : liveRooms) {
            String roomCode = (String) liveRoom.get("code");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rates = (List<Map<String, Object>>) liveRoom.get("rates");
            if (rates == null || rates.isEmpty()) continue;

            // 최저가 rate 선택
            Map<String, Object> bestRate = rates.stream()
                    .min(Comparator.comparingDouble(r -> Double.parseDouble(r.get("net").toString())))
                    .orElse(rates.get(0));

            BigDecimal netPrice = new BigDecimal(bestRate.get("net").toString());

            // DB 객실 정보 매칭 (없으면 API 데이터로 생성)
            HotelRoom dbRoom = dbRoomMap.get(roomCode);
            Map<String, Object> roomObj = new LinkedHashMap<>();
            if (dbRoom != null) {
                roomObj.put("roomId", dbRoom.getRoomId());
                roomObj.put("hotelCode", hotelCode);
                roomObj.put("roomCode", roomCode);
                roomObj.put("roomName", dbRoom.getRoomName());
                roomObj.put("roomType", dbRoom.getRoomType());
                roomObj.put("roomTypeName", dbRoom.getRoomTypeName());
                roomObj.put("characteristic", dbRoom.getCharacteristic());
                roomObj.put("characteristicName", dbRoom.getCharacteristicName());
                roomObj.put("minPax", dbRoom.getMinPax());
                roomObj.put("maxPax", dbRoom.getMaxPax());
                roomObj.put("maxAdults", dbRoom.getMaxAdults());
                roomObj.put("maxChildren", dbRoom.getMaxChildren());
                roomObj.put("availableRooms", Integer.parseInt(bestRate.getOrDefault("rooms", "1").toString()));
                roomObj.put("baseNetPrice", netPrice);
                roomObj.put("boardCode", bestRate.get("boardCode"));
                roomObj.put("boardName", bestRate.get("boardName"));
            } else {
                roomObj.put("roomId", null);
                roomObj.put("hotelCode", hotelCode);
                roomObj.put("roomCode", roomCode);
                roomObj.put("roomName", liveRoom.get("name"));
                roomObj.put("minPax", 1);
                roomObj.put("maxPax", Integer.parseInt(bestRate.getOrDefault("adults", "2").toString()));
                roomObj.put("maxAdults", Integer.parseInt(bestRate.getOrDefault("adults", "2").toString()));
                roomObj.put("maxChildren", Integer.parseInt(bestRate.getOrDefault("children", "0").toString()));
                roomObj.put("availableRooms", Integer.parseInt(bestRate.getOrDefault("rooms", "1").toString()));
                roomObj.put("baseNetPrice", netPrice);
                roomObj.put("boardCode", bestRate.get("boardCode"));
                roomObj.put("boardName", bestRate.get("boardName"));
            }

            // 판매가 계산
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("room", roomObj);
            m.put("facilities", dbRoom != null ? hotelRoomFacilityRepo.findByHotelCodeAndRoomCode(hotelCode, roomCode) : List.of());
            m.put("rateKey", bestRate.get("rateKey"));

            if (netPrice.compareTo(BigDecimal.ZERO) > 0 && profitRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal multiplier = BigDecimal.ONE.add(profitRate.divide(new BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP));
                BigDecimal salePrice = netPrice.multiply(exRate).multiply(multiplier);
                salePrice = salePrice.divide(new BigDecimal("10"), 0, java.math.RoundingMode.DOWN).multiply(new BigDecimal("10"));
                m.put("salePrice", salePrice);
            } else {
                m.put("salePrice", null);
            }
            roomData.add(m);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rooms", roomData);
        result.put("exchangeRate", exRate);
        result.put("liveMode", true);
        return result;
    }

    /**
     * 국가/도시 선택 데이터
     */
    public Map<String, Object> getSearchOptions() {
        List<HotelInfo> active = getSearchVisibleHotels();

        // 국가별 도시 목록
        Map<String, Set<String>> countryToDests = new LinkedHashMap<>();
        Map<String, String> destNames = new LinkedHashMap<>();
        Map<String, Long> destHotelCount = new LinkedHashMap<>();
        active.forEach(h -> {
            String cc = h.getCountryCode();
            String dc = h.getDestinationCode();
            countryToDests.computeIfAbsent(cc, k -> new LinkedHashSet<>()).add(dc);
            destNames.putIfAbsent(dc, h.getDestinationName());
            destHotelCount.merge(dc, 1L, Long::sum);
        });

        List<Map<String, Object>> countries = new ArrayList<>();
        countryToDests.forEach((cc, dests) -> {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("code", cc);
            c.put("nameKo", regionMapping.getCountryNameKo(cc));
            List<Map<String, Object>> destList = new ArrayList<>();
            dests.forEach(dc -> {
                Map<String, Object> d = new LinkedHashMap<>();
                d.put("code", dc);
                d.put("name", destNames.getOrDefault(dc, dc));
                d.put("hotelCount", destHotelCount.getOrDefault(dc, 0L));
                destList.add(d);
            });
            c.put("destinations", destList);
            countries.add(c);
        });

        // 대권역별 그룹핑
        List<Map<String, Object>> regions = new ArrayList<>();
        for (String region : regionMapping.getRegionOrder()) {
            List<String> regionCountries = regionMapping.getCountriesByRegion(region);
            List<Map<String, Object>> regionData = countries.stream()
                    .filter(c -> regionCountries.contains(c.get("code")))
                    .collect(Collectors.toList());
            if (!regionData.isEmpty()) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("name", region);
                r.put("countries", regionData);
                regions.add(r);
            }
        }

        // segments 목록
        Set<String> segments = new LinkedHashSet<>();
        active.forEach(h -> {
            if (h.getSegmentsCsv() != null) {
                Arrays.stream(h.getSegmentsCsv().split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(segments::add);
            }
        });

        // 숙소 유형 목록
        Set<String> types = active.stream().map(HotelInfo::getAccommodationTag).filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("countries", countries);
        result.put("regions", regions);
        result.put("segments", segments);
        result.put("accommodationTypes", types);
        return result;
    }

    /**
     * 주변 숙소 (같은 도시, 현재 호텔 제외)
     */
    public List<Map<String, Object>> getNearbyHotels(int hotelCode, int limit) {
        HotelInfo current = hotelInfoRepo.findByHotelCode(hotelCode).orElse(null);
        if (current == null) return Collections.emptyList();

        return getSearchVisibleHotels().stream()
                .filter(h -> h.getHotelCode() != hotelCode)
                .filter(h -> current.getDestinationCode() != null && current.getDestinationCode().equals(h.getDestinationCode()))
                .sorted(Comparator.comparing(h -> h.getRanking() != null ? h.getRanking() : 999))
                .limit(limit)
                .map(this::toCard)
                .collect(Collectors.toList());
    }

    private List<HotelInfo> getSearchVisibleHotels() {
        return hotelInfoRepo.findAll().stream()
                .filter(this::isSearchVisible)
                .collect(Collectors.toList());
    }

    private boolean isSearchVisible(HotelInfo hotel) {
        return Boolean.TRUE.equals(hotel.getIsActive())
                && hotel.getSalePrice() != null
                && hotel.getSalePrice().compareTo(BigDecimal.ZERO) > 0;
    }

    private Map<String, Object> toCard(HotelInfo h) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("hotelCode", h.getHotelCode());
        card.put("nameEn", h.getNameEn());
        card.put("nameKo", h.getNameKo());
        card.put("countryCode", h.getCountryCode());
        card.put("countryNameKo", regionMapping.getCountryNameKo(h.getCountryCode()));
        card.put("destinationName", h.getDestinationName());
        card.put("starRating", h.getStarRating());
        card.put("hasBreakfast", h.getHasBreakfast());
        card.put("accommodationTag", h.getAccommodationTag());
        card.put("salePrice", h.getSalePrice());
        card.put("thumbnail", h.getThumbnail());
        card.put("segmentsCsv", h.getSegmentsCsv());
        card.put("ranking", h.getRanking());
        return card;
    }

    /**
     * priceRange 파라미터를 "min~max" 형식으로 받아 연속 범위 필터링.
     * 빈 값/한쪽 생략 허용:
     *   "~100000"         → max=100000
     *   "100000~200000"   → 10만~20만
     *   "300000~"         → min=300000
     *   "46000~506790"    → 슬라이더 임의 값
     * 파싱 실패 시 필터 미적용.
     */
    private List<HotelInfo> filterByPriceRange(List<HotelInfo> list, String range) {
        if (range == null || range.isEmpty() || !range.contains("~")) return list;
        String[] parts = range.split("~", -1);
        BigDecimal min = BigDecimal.ZERO;
        BigDecimal max = new BigDecimal("99999999");
        try {
            if (parts.length >= 1 && parts[0] != null && !parts[0].isBlank()) {
                min = new BigDecimal(parts[0].trim());
            }
            if (parts.length >= 2 && parts[1] != null && !parts[1].isBlank()) {
                max = new BigDecimal(parts[1].trim());
            }
        } catch (NumberFormatException e) {
            return list;
        }
        BigDecimal fMin = min, fMax = max;
        return list.stream()
                .filter(h -> h.getSalePrice() != null
                        && h.getSalePrice().compareTo(fMin) >= 0
                        && h.getSalePrice().compareTo(fMax) <= 0)
                .collect(Collectors.toList());
    }

    private BigDecimal getExchangeRate() {
        return exchangeRateRepo.findByCurrencyFromAndCurrencyTo("EUR", "KRW")
                .map(HotelExchangeRate::getRate)
                .orElse(new BigDecimal("1450.00"));
    }
}
