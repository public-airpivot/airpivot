package com.adderwave.airpivot.api.hotel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class HotelCollectService {

    @Value("${hotelbeds.api-key}")
    private String apiKey;

    @Value("${hotelbeds.api-secret}")
    private String apiSecret;

    @Value("${hotelbeds.api-base-url}")
    private String baseUrl;

    @Value("${hotelbeds.cache-path}")
    private String cachePath;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HotelApiCounterService apiCounter;
    private final HotelImportService importService;
    private final RegionMapping regionMapping;

    private static final String IMAGE_BASE_URL = "https://photos.hotelbeds.com/giata/original/";

    public HotelCollectService(HotelApiCounterService apiCounter, HotelImportService importService, RegionMapping regionMapping) {
        this.apiCounter = apiCounter;
        this.importService = importService;
        this.regionMapping = regionMapping;
    }

    // ============================================================
    // API 인증
    // ============================================================

    private String generateSignature() {
        long timestamp = System.currentTimeMillis() / 1000;
        String toSign = apiKey + apiSecret + timestamp;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(toSign.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 서명 생성 실패", e);
        }
    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Api-key", apiKey);
        headers.set("X-Signature", generateSignature());
        headers.set("Accept", "application/json");
        headers.set("Content-Type", "application/json");
        return headers;
    }

    // ============================================================
    // 캐시 유틸
    // ============================================================

    private void ensureCacheDir() {
        File dir = new File(cachePath);
        if (!dir.exists()) dir.mkdirs();
    }

    private String getCacheFileName(String type, String... params) {
        return cachePath + "/" + type + "_" + String.join("_", params) + ".json";
    }

    // RegionMapping을 단일 진실의 원천으로 사용 (국가→지역, 국가→한글명)

    // ============================================================
    // 도시 목록 (캐싱, 페이징)
    // ============================================================

    public List<Map<String, String>> fetchDestinations() {
        ensureCacheDir();
        String cacheFile = cachePath + "/destinations.json";
        String jsonBody = null;

        File cache = new File(cacheFile);
        if (cache.exists()) {
            try {
                jsonBody = Files.readString(cache.toPath());
                System.out.println("[CACHE HIT] destinations.json");
            } catch (IOException e) { /* ignore */ }
        }

        if (jsonBody == null) {
            if (!apiCounter.hasRemaining()) {
                System.err.println("[LIMIT] 일일 API 한도 소진 - 도시 목록 조회 불가");
                return new ArrayList<>();
            }

            List<JsonNode> allPages = new ArrayList<>();
            int from = 1;
            int pageSize = 1000;
            boolean hasMore = true;

            while (hasMore && apiCounter.hasRemaining()) {
                int to = from + pageSize - 1;
                String url = baseUrl + "/hotel-content-api/1.0/locations/destinations?fields=all&language=ENG&from=" + from + "&to=" + to;
                HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
                try {
                    ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
                    apiCounter.increment();
                    JsonNode page = objectMapper.readTree(response.getBody());
                    JsonNode dests = page.path("destinations");
                    if (dests.isArray() && dests.size() > 0) {
                        for (JsonNode d : dests) allPages.add(d);
                        System.out.println("[API CALL #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] 도시 목록 페이지 from=" + from + " 가져옴: " + dests.size() + "개");
                        if (dests.size() < pageSize) {
                            hasMore = false;
                        } else {
                            from += pageSize;
                        }
                    } else {
                        hasMore = false;
                    }
                } catch (Exception e) {
                    System.err.println("[ERROR] 도시 목록 API 호출 실패 (from=" + from + "): " + e.getMessage());
                    hasMore = false;
                }
            }

            if (!allPages.isEmpty()) {
                try {
                    ArrayNode arrayNode = objectMapper.createArrayNode();
                    for (JsonNode n : allPages) arrayNode.add(n);
                    ObjectNode wrapper = objectMapper.createObjectNode();
                    wrapper.set("destinations", arrayNode);
                    jsonBody = objectMapper.writeValueAsString(wrapper);
                    Files.writeString(Path.of(cacheFile), jsonBody);
                    System.out.println("[CACHE] 전체 도시 " + allPages.size() + "개 캐싱 완료");
                } catch (Exception e) {
                    System.err.println("[ERROR] 캐시 저장 실패: " + e.getMessage());
                    return new ArrayList<>();
                }
            } else {
                return new ArrayList<>();
            }
        }

        List<Map<String, String>> destinations = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode dests = root.path("destinations");
            if (dests.isArray()) {
                for (JsonNode dest : dests) {
                    String code = dest.path("code").asText("");
                    String name = dest.path("name").path("content").asText("");
                    String countryCode = dest.path("countryCode").asText("");
                    String region = regionMapping.getRegionKey(countryCode);

                    if (!code.isEmpty() && !name.isEmpty()) {
                        Map<String, String> m = new LinkedHashMap<>();
                        m.put("code", code);
                        m.put("name", name);
                        m.put("countryCode", countryCode);
                        m.put("region", region);
                        destinations.add(m);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] 도시 목록 파싱 실패: " + e.getMessage());
        }

        destinations.sort(Comparator.comparing(m -> m.get("name")));
        return destinations;
    }

    // ============================================================
    // 지역 → 국가 → 도시 계층 구조
    // ============================================================

    public Map<String, Object> getDestinationsHierarchy() {
        List<Map<String, String>> all = fetchDestinations();

        Map<String, Map<String, List<Map<String, String>>>> hierarchy = new LinkedHashMap<>();
        for (String r : regionMapping.getRegionKeyOrder()) hierarchy.put(r, new TreeMap<>());

        for (Map<String, String> dest : all) {
            String region = dest.get("region");
            String cc = dest.get("countryCode");
            hierarchy.computeIfAbsent(region, k -> new TreeMap<>())
                     .computeIfAbsent(cc, k -> new ArrayList<>())
                     .add(dest);
        }

        hierarchy.entrySet().removeIf(e -> e.getValue().isEmpty());

        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : hierarchy.entrySet()) {
            String region = entry.getKey();
            List<Map<String, Object>> countries = new ArrayList<>();
            int totalCities = 0;

            for (var cEntry : entry.getValue().entrySet()) {
                String cc = cEntry.getKey();
                List<Map<String, String>> cities = cEntry.getValue();
                totalCities += cities.size();

                Map<String, Object> country = new LinkedHashMap<>();
                country.put("code", cc);
                country.put("name", regionMapping.getCountryNameKo(cc));
                country.put("cityCount", cities.size());
                country.put("cities", cities);
                countries.add(country);
            }

            countries.sort((a, b) -> (int) b.get("cityCount") - (int) a.get("cityCount"));

            Map<String, Object> regionData = new LinkedHashMap<>();
            regionData.put("totalCities", totalCities);
            regionData.put("countries", countries);
            result.put(region, regionData);
        }

        return result;
    }

    // ============================================================
    // 호텔 검색 (캐싱)
    // ============================================================

    public List<Map<String, Object>> searchHotels(String destinationCode, String checkIn, String checkOut, int adults) {
        ensureCacheDir();
        String cacheFile = getCacheFileName("search", destinationCode, checkIn, checkOut, String.valueOf(adults));

        String jsonBody = null;

        File cache = new File(cacheFile);
        if (cache.exists()) {
            try {
                jsonBody = Files.readString(cache.toPath());
                System.out.println("[CACHE HIT] " + cacheFile);
            } catch (IOException e) { /* ignore */ }
        }

        if (jsonBody == null) {
            if (!apiCounter.hasRemaining()) {
                System.err.println("[LIMIT] 일일 API 한도 소진");
                return new ArrayList<>();
            }
            String url = baseUrl + "/hotel-api/1.0/hotels";
            String requestBody = """
                {
                    "stay": { "checkIn": "%s", "checkOut": "%s" },
                    "occupancies": [{ "rooms": 1, "adults": %d, "children": 0 }],
                    "destination": { "code": "%s" }
                }
                """.formatted(checkIn, checkOut, adults, destinationCode);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, getHeaders());
            try {
                ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
                apiCounter.increment();
                jsonBody = response.getBody();
                int total = 0;
                try {
                    total = objectMapper.readTree(jsonBody).path("hotels").path("total").asInt(0);
                } catch (Exception ignore) { /* 파싱 실패 시 total=0 처리 */ }

                if (total > 0) {
                    Files.writeString(Path.of(cacheFile), jsonBody);
                    System.out.println("[API CALL #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] 검색 결과 캐싱: " + cacheFile);
                } else {
                    System.out.println("[API CALL #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] 검색 결과 없음 — 캐시 스킵: " + destinationCode);
                }
            } catch (Exception e) {
                System.err.println("[ERROR] 검색 API 호출 실패: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        List<Map<String, Object>> hotelList = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(jsonBody);
            JsonNode hotels = root.path("hotels").path("hotels");

            if (hotels.isArray()) {
                for (JsonNode hotel : hotels) {
                    Map<String, Object> dto = new LinkedHashMap<>();
                    dto.put("code", hotel.path("code").asInt());
                    dto.put("name", hotel.path("name").asText());
                    dto.put("categoryName", hotel.path("categoryName").asText());
                    dto.put("zoneName", hotel.path("zoneName").asText());
                    JsonNode rooms = hotel.path("rooms");
                    dto.put("totalRooms", rooms.isArray() ? rooms.size() : 0);
                    dto.put("minPrice", extractMinPrice(rooms));
                    hotelList.add(dto);
                }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] JSON 파싱 실패: " + e.getMessage());
        }

        return hotelList;
    }

    // ============================================================
    // 실시간 단일 호텔 검색 (캐시 안 함)
    // ============================================================

    /**
     * 특정 호텔의 실시간 객실 가용/가격을 Hotelbeds Search API로 조회.
     * 반환: rooms 배열 [{code, name, rates: [{rateKey, net, boardCode, boardName, rooms, adults, children}]}]
     */
    public Map<String, Object> searchHotelLive(int hotelCode, String checkIn, String checkOut, int adults) {
        if (!apiCounter.hasRemaining()) {
            return Map.of("error", "API 일일 한도 소진", "rooms", List.of());
        }

        String url = baseUrl + "/hotel-api/1.0/hotels";
        String requestBody = """
            {
                "stay": { "checkIn": "%s", "checkOut": "%s" },
                "occupancies": [{ "rooms": 1, "adults": %d, "children": 0 }],
                "hotels": { "hotel": [%d] }
            }
            """.formatted(checkIn, checkOut, adults, hotelCode);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, getHeaders());
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            apiCounter.increment();
            System.out.println("[LIVE API #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] 호텔 실시간 조회: " + hotelCode);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode hotels = root.path("hotels").path("hotels");

            if (!hotels.isArray() || hotels.isEmpty()) {
                return Map.of("available", false, "rooms", List.of(), "apiCount", apiCounter.getCount());
            }

            JsonNode hotel = hotels.get(0);
            List<Map<String, Object>> roomList = new ArrayList<>();
            JsonNode rooms = hotel.path("rooms");
            if (rooms.isArray()) {
                for (JsonNode room : rooms) {
                    Map<String, Object> roomDto = new LinkedHashMap<>();
                    roomDto.put("code", room.path("code").asText());
                    roomDto.put("name", room.path("name").asText());

                    List<Map<String, Object>> rates = new ArrayList<>();
                    for (JsonNode rate : room.path("rates")) {
                        Map<String, Object> r = new LinkedHashMap<>();
                        r.put("rateKey", rate.path("rateKey").asText());
                        r.put("net", rate.path("net").asText());
                        r.put("boardCode", rate.path("boardCode").asText());
                        r.put("boardName", rate.path("boardName").asText());
                        r.put("rooms", rate.path("rooms").asInt(1));
                        r.put("adults", rate.path("adults").asInt(2));
                        r.put("children", rate.path("children").asInt(0));
                        rates.add(r);
                    }
                    roomDto.put("rates", rates);
                    roomList.add(roomDto);
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("available", true);
            result.put("hotelCode", hotel.path("code").asInt());
            result.put("hotelName", hotel.path("name").asText());
            result.put("rooms", roomList);
            result.put("apiCount", apiCounter.getCount());
            return result;
        } catch (Exception e) {
            System.err.println("[ERROR] 실시간 검색 실패 (code=" + hotelCode + "): " + e.getMessage());
            return Map.of("error", e.getMessage(), "rooms", List.of());
        }
    }

    /**
     * Hotelbeds Booking 취소 API 호출 (테스트 환경)
     * DELETE /hotel-api/1.0/bookings/{reference}?cancellationFlag=CANCELLATION
     */
    public Map<String, Object> cancelBookingLive(String hotelbedsReference) {
        if (hotelbedsReference == null || hotelbedsReference.isBlank()) {
            return Map.of("success", false, "error", "Hotelbeds 예약 번호가 없습니다.");
        }
        if (!apiCounter.hasRemaining()) {
            return Map.of("success", false, "error", "API 일일 한도 소진");
        }

        String url = baseUrl + "/hotel-api/1.0/bookings/" + hotelbedsReference + "?cancellationFlag=CANCELLATION";
        HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            apiCounter.increment();
            System.out.println("[LIVE CANCEL #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] " + hotelbedsReference);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode booking = root.path("booking");

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", true);
            result.put("reference", booking.path("reference").asText());
            result.put("status", booking.path("status").asText());
            result.put("cancellationReference", booking.path("cancellationReference").asText());
            result.put("apiCount", apiCounter.getCount());
            return result;
        } catch (Exception e) {
            System.err.println("[ERROR] 실시간 취소 실패 (ref=" + hotelbedsReference + "): " + e.getMessage());
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("error", e.getMessage());
            return err;
        }
    }

    /**
     * Hotelbeds Booking API 호출 (테스트 환경)
     */
    public Map<String, Object> createBookingLive(String rateKey, String holderFirstName, String holderLastName, String clientReference) {
        if (!apiCounter.hasRemaining()) {
            return Map.of("error", "API 일일 한도 소진");
        }

        String url = baseUrl + "/hotel-api/1.0/bookings";
        String requestBody = """
            {
                "holder": { "name": "%s", "surname": "%s" },
                "clientReference": "%s",
                "rooms": [{
                    "rateKey": "%s",
                    "paxes": [{ "roomId": 1, "type": "AD", "name": "%s", "surname": "%s" }]
                }]
            }
            """.formatted(holderFirstName, holderLastName, clientReference, rateKey, holderFirstName, holderLastName);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, getHeaders());
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            apiCounter.increment();
            System.out.println("[LIVE BOOKING #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "]");

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode booking = root.path("booking");

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", true);
            result.put("reference", booking.path("reference").asText());
            result.put("status", booking.path("status").asText());
            result.put("apiCount", apiCounter.getCount());
            return result;
        } catch (Exception e) {
            System.err.println("[ERROR] 실시간 예약 실패: " + e.getMessage());
            return Map.of("error", e.getMessage(), "success", false);
        }
    }

    // ============================================================
    // 호텔 상세 수집 (캐싱)
    // ============================================================

    public int fetchHotelDetails(int hotelCode) {
        ensureCacheDir();
        String cacheFile = getCacheFileName("hotel", String.valueOf(hotelCode));

        File cache = new File(cacheFile);
        if (cache.exists()) return 0; // 이미 캐시 있음

        if (!apiCounter.hasRemaining()) {
            System.err.println("[LIMIT] 일일 API 한도 소진");
            return -1;
        }

        String url = baseUrl + "/hotel-content-api/1.0/hotels/" + hotelCode + "/details?language=ENG&useSecondaryLanguage=false";
        HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            apiCounter.increment();
            Files.writeString(Path.of(cacheFile), response.getBody());
            System.out.println("[API CALL #" + apiCounter.getCount() + "/" + apiCounter.getLimit() + "] 호텔 상세 캐싱: " + cacheFile);

            JsonNode root = objectMapper.readTree(response.getBody());
            int imageCount = root.path("hotel").path("images").size();
            return imageCount;
        } catch (Exception e) {
            System.err.println("[ERROR] 호텔 상세 API 호출 실패 (code=" + hotelCode + "): " + e.getMessage());
            return -1;
        }
    }

    // ============================================================
    // 수집 실행 (검색 + 상세 수집 루프)
    // ============================================================

    public Map<String, Object> collectData(String destination, String checkIn, String checkOut, int adults, int maxDetails) {
        int collected = 0;
        int skipped = 0;
        List<String> collectedHotels = new ArrayList<>();

        if (!apiCounter.hasRemaining()) {
            return Map.of("success", false, "message", "일일 API 한도(" + apiCounter.getLimit() + "회) 소진",
                         "collected", 0, "remaining", 0);
        }

        List<Map<String, Object>> hotels = searchHotels(destination, checkIn, checkOut, adults);
        if (hotels.isEmpty()) {
            return Map.of("success", false, "message", "해당 도시(" + destination + ")에 검색 결과가 없습니다",
                         "collected", 0, "remaining", apiCounter.getRemaining());
        }

        int limit = Math.min(maxDetails, hotels.size());
        for (int i = 0; i < limit; i++) {
            if (!apiCounter.hasRemaining()) break;

            int code = (int) hotels.get(i).get("code");
            String name = (String) hotels.get(i).get("name");

            File cacheFile = new File(cachePath + "/hotel_" + code + ".json");
            if (cacheFile.exists()) {
                skipped++;
                continue;
            }

            int result = fetchHotelDetails(code);
            if (result >= 0) {
                collected++;
                collectedHotels.add(code + " (" + name + ")");
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("totalHotels", hotels.size());
        response.put("collected", collected);
        response.put("skipped", skipped);
        response.put("collectedHotels", collectedHotels);
        response.put("apiCount", apiCounter.getCount());
        response.put("remaining", apiCounter.getRemaining());
        return response;
    }

    // ============================================================
    // 캐시 파일 관리
    // ============================================================

    public List<String> getCacheFileList() {
        ensureCacheDir();
        try (Stream<Path> paths = Files.list(Paths.get(cachePath))) {
            return paths
                .filter(p -> p.toString().endsWith(".json"))
                .map(p -> p.getFileName().toString())
                .sorted()
                .collect(Collectors.toList());
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public String getCacheFileContent(String fileName) {
        try {
            Path path = Paths.get(cachePath, fileName);
            if (!path.toFile().exists()) return null;
            String raw = Files.readString(path);
            JsonNode node = objectMapper.readTree(raw);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (IOException e) {
            return "파일 읽기 실패: " + e.getMessage();
        }
    }

    public boolean deleteCacheFile(String fileName) {
        try {
            Path path = Paths.get(cachePath, fileName);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }

    // ============================================================
    // 캐시 파일명 파싱
    // ============================================================

    public String[] parseSearchParams(String fileName) {
        String name = fileName.replace("search_", "").replace(".json", "");
        String[] parts = name.split("_");
        return parts.length >= 4 ? parts : new String[]{"?", "?", "?", "?"};
    }

    public String parseHotelName(String fileName) {
        try {
            Path path = Paths.get(cachePath, fileName);
            if (!path.toFile().exists()) return "";
            String raw = Files.readString(path);
            JsonNode root = objectMapper.readTree(raw);
            return root.path("hotel").path("name").path("content").asText(
                root.path("hotel").path("name").asText("알 수 없음")
            );
        } catch (Exception e) {
            return "알 수 없음";
        }
    }

    // ============================================================
    // 수집 현황 통계
    // ============================================================

    public List<Map<String, Object>> getCollectionStats() {
        ensureCacheDir();
        List<Map<String, Object>> stats = new ArrayList<>();

        // 1. 검색 캐시에서 도시별 전체 호텔 수
        Map<String, Map<String, Object>> cityMap = new LinkedHashMap<>();
        try (Stream<Path> paths = Files.list(Paths.get(cachePath))) {
            List<Path> searchFiles = paths
                .filter(p -> p.getFileName().toString().startsWith("search_"))
                .collect(Collectors.toList());

            for (Path file : searchFiles) {
                String[] params = parseSearchParams(file.getFileName().toString());
                String destCode = params[0];

                String raw = Files.readString(file);
                JsonNode root = objectMapper.readTree(raw);
                JsonNode hotelsNode = root.path("hotels");
                int total = hotelsNode.path("total").asInt(0);

                Map<String, Object> existing = cityMap.get(destCode);
                if (existing != null) {
                    int existingTotal = (int) existing.get("totalHotels");
                    if (total > existingTotal) existing.put("totalHotels", total);
                } else {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("destCode", destCode);
                    entry.put("totalHotels", total);
                    cityMap.put(destCode, entry);
                }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] 수집 현황 조회 실패: " + e.getMessage());
        }

        // 2. 호텔 상세 캐시에서 도시별 수집된 호텔 수
        Map<String, List<String>> collectedByDest = new LinkedHashMap<>();
        try (Stream<Path> paths = Files.list(Paths.get(cachePath))) {
            List<Path> hotelFiles = paths
                .filter(p -> p.getFileName().toString().startsWith("hotel_"))
                .collect(Collectors.toList());

            for (Path file : hotelFiles) {
                try {
                    String raw = Files.readString(file);
                    JsonNode root = objectMapper.readTree(raw);
                    JsonNode hotel = root.path("hotel");
                    String destCode = hotel.path("destination").path("code").asText("");
                    String hotelName = hotel.path("name").path("content").asText(
                        hotel.path("name").asText("알 수 없음")
                    );
                    int hotelCode = hotel.path("code").asInt();

                    if (!destCode.isEmpty()) {
                        collectedByDest.computeIfAbsent(destCode, k -> new ArrayList<>())
                            .add(hotelCode + " - " + hotelName);
                    }
                } catch (Exception e) { /* skip broken file */ }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] 호텔 캐시 스캔 실패: " + e.getMessage());
        }

        // 3. 통합
        Set<String> allDests = new LinkedHashSet<>(cityMap.keySet());
        allDests.addAll(collectedByDest.keySet());

        for (String destCode : allDests) {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("destCode", destCode);

            String destName = destCode;
            String countryCode = "";
            String countryName = "";

            try (Stream<Path> paths = Files.list(Paths.get(cachePath))) {
                Optional<Path> anyHotel = paths
                    .filter(p -> p.getFileName().toString().startsWith("hotel_"))
                    .filter(p -> {
                        try {
                            String r = Files.readString(p);
                            return objectMapper.readTree(r).path("hotel").path("destination").path("code").asText("").equals(destCode);
                        } catch (Exception e) { return false; }
                    })
                    .findFirst();

                if (anyHotel.isPresent()) {
                    String r = Files.readString(anyHotel.get());
                    JsonNode hotel = objectMapper.readTree(r).path("hotel");
                    destName = hotel.path("destination").path("name").path("content").asText(destCode);
                    countryCode = hotel.path("country").path("code").asText("");
                    countryName = regionMapping.getCountryNameKo(countryCode);
                }
            } catch (Exception e) { /* ignore */ }

            stat.put("destName", destName);
            stat.put("countryCode", countryCode);
            stat.put("countryName", countryName);
            stat.put("region", regionMapping.getRegion(countryCode));

            int collected = collectedByDest.containsKey(destCode) ? collectedByDest.get(destCode).size() : 0;
            int totalHotels = cityMap.containsKey(destCode) ? (int) cityMap.get(destCode).get("totalHotels") : -1;

            stat.put("collectedCount", collected);
            stat.put("totalHotels", totalHotels);
            stat.put("collectedHotels", collectedByDest.getOrDefault(destCode, new ArrayList<>()));

            stats.add(stat);
        }

        stats.sort(Comparator.comparing((Map<String, Object> m) -> (String) m.get("countryName"))
                             .thenComparing(m -> (String) m.get("destName")));
        return stats;
    }

    // ============================================================
    // 유틸
    // ============================================================

    private String extractMinPrice(JsonNode rooms) {
        double min = Double.MAX_VALUE;
        if (rooms.isArray()) {
            for (JsonNode room : rooms) {
                for (JsonNode rate : room.path("rates")) {
                    double net = rate.path("net").asDouble(Double.MAX_VALUE);
                    if (net < min) min = net;
                }
            }
        }
        return min == Double.MAX_VALUE ? "N/A" : String.format("%.2f", min);
    }

    // ============================================================
    // 캐시 호텔 미리보기 (JSON → 기본정보 + CDN 이미지 URL)
    // ============================================================

    public Map<String, Object> previewCachedHotel(int hotelCode) {
        ensureCacheDir();
        String cacheFile = cachePath + "/hotel_" + hotelCode + ".json";
        File file = new File(cacheFile);
        if (!file.exists()) {
            return Map.of("error", "캐시 파일 없음: hotel_" + hotelCode + ".json");
        }

        try {
            String raw = Files.readString(file.toPath());
            JsonNode root = objectMapper.readTree(raw);
            JsonNode hotel = root.path("hotel");

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("hotelCode", hotel.path("code").asInt());
            result.put("name", hotel.path("name").path("content").asText(hotel.path("name").asText("")));
            result.put("countryCode", hotel.path("country").path("code").asText(""));
            result.put("destinationCode", hotel.path("destination").path("code").asText(""));
            result.put("destinationName", hotel.path("destination").path("name").path("content").asText(""));
            result.put("address", hotel.path("address").path("content").asText(""));
            result.put("category", hotel.path("category").path("description").path("content").asText(""));

            // 이미지 (CDN URL 포함)
            List<Map<String, String>> images = new ArrayList<>();
            JsonNode imagesNode = hotel.path("images");
            if (imagesNode.isArray()) {
                int count = 0;
                for (JsonNode img : imagesNode) {
                    if (count >= 20) break;
                    String path = img.path("path").asText("");
                    if (path.isEmpty()) continue;
                    Map<String, String> imgMap = new LinkedHashMap<>();
                    imgMap.put("url", IMAGE_BASE_URL + path);
                    imgMap.put("type", img.path("type").path("code").asText(""));
                    imgMap.put("typeDesc", img.path("type").path("description").path("content").asText(""));
                    images.add(imgMap);
                    count++;
                }
            }
            result.put("images", images);
            result.put("totalImages", imagesNode.isArray() ? imagesNode.size() : 0);

            return result;
        } catch (Exception e) {
            return Map.of("error", "파싱 실패: " + e.getMessage());
        }
    }

    // ============================================================
    // 캐시 호텔 목록 (도시별 그룹핑)
    // ============================================================

    public Map<String, Object> getCachedHotelsGrouped() {
        ensureCacheDir();
        Map<String, List<Map<String, Object>>> byDest = new LinkedHashMap<>();
        int total = 0;

        try (Stream<Path> paths = Files.list(Paths.get(cachePath))) {
            List<Path> hotelFiles = paths
                .filter(p -> p.getFileName().toString().startsWith("hotel_") && p.toString().endsWith(".json"))
                .sorted()
                .collect(Collectors.toList());

            for (Path file : hotelFiles) {
                try {
                    String raw = Files.readString(file);
                    JsonNode root = objectMapper.readTree(raw);
                    JsonNode hotel = root.path("hotel");

                    String destCode = hotel.path("destination").path("code").asText("unknown");
                    String destName = hotel.path("destination").path("name").path("content").asText(destCode);
                    String countryCode = hotel.path("country").path("code").asText("");

                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("hotelCode", hotel.path("code").asInt());
                    entry.put("name", hotel.path("name").path("content").asText(hotel.path("name").asText("")));
                    entry.put("category", hotel.path("category").path("description").path("content").asText(""));
                    entry.put("countryCode", countryCode);
                    entry.put("destCode", destCode);
                    entry.put("destName", destName);

                    // 첫 번째 이미지를 썸네일로
                    JsonNode images = hotel.path("images");
                    if (images.isArray() && images.size() > 0) {
                        String path = images.get(0).path("path").asText("");
                        entry.put("thumbnail", path.isEmpty() ? "" : IMAGE_BASE_URL + path);
                    } else {
                        entry.put("thumbnail", "");
                    }
                    entry.put("imageCount", images.isArray() ? images.size() : 0);

                    String key = destCode + " - " + destName + " (" + regionMapping.getCountryNameKo(countryCode) + ")";
                    byDest.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
                    total++;
                } catch (Exception e) { /* skip broken file */ }
            }
        } catch (Exception e) {
            return Map.of("error", "캐시 디렉토리 읽기 실패: " + e.getMessage());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalHotels", total);
        result.put("destinations", byDest);
        return result;
    }

    // ============================================================
    // 단일 호텔 JSON → DB import
    // ============================================================

    public Map<String, Object> importSingleHotelFromCache(int hotelCode) {
        ensureCacheDir();
        String cacheFile = cachePath + "/hotel_" + hotelCode + ".json";
        File file = new File(cacheFile);
        if (!file.exists()) {
            return Map.of("success", false, "message", "캐시 파일 없음: hotel_" + hotelCode + ".json");
        }

        try {
            String json = Files.readString(file.toPath());
            JSONObject root = new JSONObject(json);
            JSONObject hotel = root.getJSONObject("hotel");
            importService.doImportSingleHotel(hotel);

            // search 캐시에서 가격 찾아 설정
            updateCostPriceFromSearchCache(hotelCode);

            return Map.of("success", true, "hotelCode", hotelCode, "message", "DB 저장 완료");
        } catch (Exception e) {
            return Map.of("success", false, "message", "import 실패: " + e.getMessage());
        }
    }

    /**
     * search_*.json에서 특정 호텔의 minRate를 찾아 cost_price에 설정
     */
    private void updateCostPriceFromSearchCache(int hotelCode) {
        ensureCacheDir();
        try (Stream<Path> files = Files.list(Path.of(cachePath))) {
            List<Path> searchFiles = files
                    .filter(p -> p.getFileName().toString().startsWith("search_") && p.toString().endsWith(".json"))
                    .collect(Collectors.toList());

            for (Path sf : searchFiles) {
                String raw = Files.readString(sf);
                JsonNode root = objectMapper.readTree(raw);
                JsonNode hotels = root.path("hotels").path("hotels");
                if (!hotels.isArray()) continue;

                for (JsonNode h : hotels) {
                    if (h.path("code").asInt() == hotelCode) {
                        String minRateStr = h.path("minRate").asText("0");
                        BigDecimal minRate = new BigDecimal(minRateStr);
                        if (minRate.compareTo(BigDecimal.ZERO) > 0) {
                            com.adderwave.airpivot.api.hotel.entity.HotelInfo info =
                                    importService.getHotelInfoRepo().findByHotelCode(hotelCode).orElse(null);
                            if (info != null) {
                                info.setCostPrice(minRate);
                                info.setCostUpdatedAt(java.time.LocalDateTime.now());
                                importService.getHotelInfoRepo().save(info);
                            }
                        }
                        return;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[WARN] cost_price 업데이트 실패 (code=" + hotelCode + "): " + e.getMessage());
        }
    }
}
