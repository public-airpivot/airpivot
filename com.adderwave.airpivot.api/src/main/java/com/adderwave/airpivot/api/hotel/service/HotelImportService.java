package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import com.adderwave.airpivot.api.hotel.entity.*;
import com.adderwave.airpivot.api.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@Service
@Slf4j
public class HotelImportService {

    private final HotelInfoRepository hotelInfoRepo;
    private final HotelImageRepository hotelImageRepo;
    private final HotelFacilityRepository hotelFacilityRepo;
    private final HotelInterestPointRepository hotelInterestPointRepo;
    private final HotelTerminalRepository hotelTerminalRepo;
    private final HotelRoomRepository hotelRoomRepo;
    private final HotelRoomFacilityRepository hotelRoomFacilityRepo;
    private final RegionMapping regionMapping;
    private final HotelImportService self;
    private final TaskProgressHolder progressHolder;

    @Value("${hotelbeds.cache-path:D:/hotelbeds-test/cache}")
    private String cachePath;

    public HotelImportService(
            HotelInfoRepository hotelInfoRepo,
            HotelImageRepository hotelImageRepo,
            HotelFacilityRepository hotelFacilityRepo,
            HotelInterestPointRepository hotelInterestPointRepo,
            HotelTerminalRepository hotelTerminalRepo,
            HotelRoomRepository hotelRoomRepo,
            HotelRoomFacilityRepository hotelRoomFacilityRepo,
            RegionMapping regionMapping,
            TaskProgressHolder progressHolder,
            @Lazy HotelImportService self) {
        this.hotelInfoRepo = hotelInfoRepo;
        this.hotelImageRepo = hotelImageRepo;
        this.hotelFacilityRepo = hotelFacilityRepo;
        this.hotelInterestPointRepo = hotelInterestPointRepo;
        this.hotelTerminalRepo = hotelTerminalRepo;
        this.hotelRoomRepo = hotelRoomRepo;
        this.hotelRoomFacilityRepo = hotelRoomFacilityRepo;
        this.regionMapping = regionMapping;
        this.progressHolder = progressHolder;
        this.self = self;
    }

    public HotelInfoRepository getHotelInfoRepo() { return hotelInfoRepo; }

    /**
     * cache 폴더의 hotel_*.json을 전부 읽어서 DB에 import
     */
    /**
     * cache 폴더의 hotel_*.json 중 DB에 없는 것만 import (신규만)
     */
    public Map<String, Object> importHotels() {
        int created = 0, skipped = 0, failed = 0;
        List<String> errors = new ArrayList<>();

        // 1. DB에 이미 있는 호텔코드를 한번에 조회 (인덱스 역할)
        Set<Integer> existingCodes = new HashSet<>(hotelInfoRepo.findAllHotelCodes());
        log.info("DB에 이미 존재하는 호텔: {}개", existingCodes.size());

        // 2. 캐시 파일 목록
        List<Path> hotelFiles;
        try (Stream<Path> files = Files.list(Path.of(cachePath))) {
            hotelFiles = files
                    .filter(p -> p.getFileName().toString().startsWith("hotel_") && p.toString().endsWith(".json"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            log.error("Cannot read cache directory: {}", cachePath, e);
            errors.add("Cannot read cache directory: " + e.getMessage());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("errors", errors);
            return result;
        }

        log.info("캐시 파일: {}개 / DB 기존: {}개 → 신규 대상: ~{}개",
                hotelFiles.size(), existingCodes.size(), hotelFiles.size() - existingCodes.size());

        // 3. 진행 상태 시작 (1단계: DB 저장)
        progressHolder.start("import", hotelFiles.size(), "DB 저장 진행 중");

        // 4. 신규만 import
        for (Path file : hotelFiles) {
            progressHolder.increment("import");
            try {
                String fileName = file.getFileName().toString();
                String codeStr = fileName.replace("hotel_", "").replace(".json", "");
                int hotelCode = Integer.parseInt(codeStr);

                if (existingCodes.contains(hotelCode)) {
                    skipped++;
                    continue;
                }

                String json = Files.readString(file);
                JSONObject root = new JSONObject(json);
                JSONObject hotel = root.getJSONObject("hotel");
                self.doImportSingleHotel(hotel);
                created++;
            } catch (Exception e) {
                failed++;
                errors.add(file.getFileName().toString() + ": " + e.getMessage());
                log.error("Failed to import {}: {}", file.getFileName(), e.getMessage(), e);
            }
        }

        String msg = "신규: " + created + " | 스킵: " + skipped + " | 실패: " + failed;
        progressHolder.finish("import", msg);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("created", created);
        result.put("skipped", skipped);
        result.put("failed", failed);
        result.put("total", hotelFiles.size());
        if (!errors.isEmpty()) result.put("errors", errors);
        return result;
    }

    /**
     * 단일 호텔 JSON → DB (트랜잭션 단위)
     */
    @Transactional
    public void doImportSingleHotel(JSONObject hotel) {
        int hotelCode = hotel.getInt("code");

        // 1. HotelInfo (UPSERT)
        HotelInfo info = hotelInfoRepo.findByHotelCode(hotelCode).orElse(new HotelInfo());
        populateHotelInfo(info, hotel);
        hotelInfoRepo.save(info);

        // 2. 종속 데이터 삭제 후 재삽입
        hotelImageRepo.deleteByHotelCode(hotelCode);
        hotelFacilityRepo.deleteByHotelCode(hotelCode);
        hotelInterestPointRepo.deleteByHotelCode(hotelCode);
        hotelTerminalRepo.deleteByHotelCode(hotelCode);
        hotelRoomRepo.deleteByHotelCode(hotelCode);
        hotelRoomFacilityRepo.deleteByHotelCode(hotelCode);

        // 3. Images
        if (hotel.has("images")) {
            importImages(hotelCode, hotel.getJSONArray("images"));
        }

        // 4. Facilities
        if (hotel.has("facilities")) {
            importFacilities(hotelCode, hotel.getJSONArray("facilities"));
        }

        // 5. InterestPoints
        if (hotel.has("interestPoints")) {
            importInterestPoints(hotelCode, hotel.getJSONArray("interestPoints"));
        }

        // 6. Terminals
        if (hotel.has("terminals")) {
            importTerminals(hotelCode, hotel.getJSONArray("terminals"));
        }

        // 7. Rooms
        if (hotel.has("rooms")) {
            importRooms(hotelCode, hotel.getJSONArray("rooms"));
        }
    }

    private void populateHotelInfo(HotelInfo info, JSONObject hotel) {
        int hotelCode = hotel.getInt("code");
        info.setHotelCode(hotelCode);
        info.setNameEn(getContentString(hotel, "name"));
        info.setCountryCode(hotel.optJSONObject("country") != null ? hotel.getJSONObject("country").optString("code") : null);
        info.setDestinationCode(hotel.optJSONObject("destination") != null ? hotel.getJSONObject("destination").optString("code") : null);
        info.setDestinationName(hotel.optJSONObject("destination") != null ? getContentString(hotel.getJSONObject("destination"), "name") : null);
        info.setZoneName(hotel.optJSONObject("zone") != null ? hotel.getJSONObject("zone").optString("name") : null);
        info.setDescription(getContentString(hotel, "description"));
        info.setAddress(getContentString(hotel, "address"));
        info.setPostalCode(hotel.optString("postalCode", null));
        info.setCity(hotel.optJSONObject("city") != null ? hotel.getJSONObject("city").optString("content") : null);
        info.setEmail(hotel.optString("email", null));
        info.setWeb(hotel.optString("web", null));

        // 좌표
        JSONObject coords = hotel.optJSONObject("coordinates");
        if (coords != null) {
            info.setLatitude(BigDecimal.valueOf(coords.optDouble("latitude", 0)));
            info.setLongitude(BigDecimal.valueOf(coords.optDouble("longitude", 0)));
        }

        // 성급
        JSONObject category = hotel.optJSONObject("category");
        if (category != null) {
            info.setStarRating(regionMapping.parseStarRating(category.optString("code")));
        }

        // 숙소 유형
        JSONObject accType = hotel.optJSONObject("accommodationType");
        if (accType != null) {
            String typeCode = accType.optString("code", "H");
            info.setAccommodationType(typeCode);
            info.setAccommodationTag(regionMapping.getAccommodationTag(typeCode));
        }

        // 조식 여부
        boolean hasBreakfast = false;
        if (hotel.has("boards")) {
            JSONArray boards = hotel.getJSONArray("boards");
            for (int i = 0; i < boards.length(); i++) {
                String boardCode = boards.getJSONObject(i).optString("code");
                if ("BB".equals(boardCode) || "FB".equals(boardCode) || "AI".equals(boardCode) || "HB".equals(boardCode)) {
                    hasBreakfast = true;
                    break;
                }
            }
        }
        info.setHasBreakfast(hasBreakfast);

        // Ranking
        info.setRanking(hotel.optInt("ranking", 999));

        // S2C Rating
        info.setS2cRating(hotel.optString("S2C", null));

        // Chain
        JSONObject chain = hotel.optJSONObject("chain");
        if (chain != null) {
            info.setChainCode(chain.optString("code", null));
            info.setChainName(getContentString(chain, "description"));
        }

        // Phone
        if (hotel.has("phones")) {
            JSONArray phones = hotel.getJSONArray("phones");
            for (int i = 0; i < phones.length(); i++) {
                JSONObject phone = phones.getJSONObject(i);
                if ("PHONEHOTEL".equals(phone.optString("phoneType")) || "PHONEBOOKING".equals(phone.optString("phoneType"))) {
                    info.setPhone(phone.optString("phoneNumber"));
                    break;
                }
            }
            if (info.getPhone() == null && phones.length() > 0) {
                info.setPhone(phones.getJSONObject(0).optString("phoneNumber"));
            }
        }

        // Segments (CSV)
        if (hotel.has("segments")) {
            JSONArray segments = hotel.getJSONArray("segments");
            List<String> segNames = new ArrayList<>();
            for (int i = 0; i < segments.length(); i++) {
                String desc = getContentString(segments.getJSONObject(i), "description");
                if (desc != null) segNames.add(desc);
            }
            info.setSegmentsCsv(String.join(",", segNames));
        }

        // 기존 수익률/활성 상태는 유지 (UPSERT 시)
        if (info.getIsActive() == null) info.setIsActive(false);
        if (info.getProfitRate() == null) info.setProfitRate(BigDecimal.ZERO);
        if (info.getSalePrice() == null) info.setSalePrice(BigDecimal.ZERO);
    }

    private void importImages(int hotelCode, JSONArray images) {
        // 유형별로 그룹핑
        Map<String, List<JSONObject>> byType = new LinkedHashMap<>();
        Map<String, Map<String, List<JSONObject>>> habByRoom = new LinkedHashMap<>();

        for (int i = 0; i < images.length(); i++) {
            JSONObject img = images.getJSONObject(i);
            String type = img.optJSONObject("type") != null ? img.getJSONObject("type").optString("code", "GEN") : "GEN";

            if ("HAB".equals(type)) {
                String roomType = img.optString("roomType", "UNKNOWN");
                habByRoom.computeIfAbsent(type, k -> new LinkedHashMap<>())
                        .computeIfAbsent(roomType, k -> new ArrayList<>())
                        .add(img);
            } else {
                byType.computeIfAbsent(type, k -> new ArrayList<>()).add(img);
            }
        }

        List<HotelImage> toSave = new ArrayList<>();
        String thumbnail = null;

        // 비-HAB 유형: 유형당 최대 5장
        for (Map.Entry<String, List<JSONObject>> entry : byType.entrySet()) {
            String type = entry.getKey();
            List<JSONObject> imgs = entry.getValue();
            imgs.sort(Comparator.comparingInt(o -> o.optInt("visualOrder", 9999)));
            int count = 0;
            for (JSONObject img : imgs) {
                if (count >= 5) break;
                String path = img.optString("path", "");
                if (path.isEmpty()) continue;

                HotelImage hi = HotelImage.builder()
                        .hotelCode(hotelCode)
                        .originPath(path)
                        .imageType(type)
                        .visualOrder(img.optInt("visualOrder", 9999))
                        .build();
                toSave.add(hi);

                if ("GEN".equals(type) && thumbnail == null) {
                    thumbnail = path;
                }
                count++;
            }
        }

        // HAB 유형: 객실 타입당 최대 5장
        Map<String, List<JSONObject>> habRooms = habByRoom.getOrDefault("HAB", Collections.emptyMap());
        for (Map.Entry<String, List<JSONObject>> entry : habRooms.entrySet()) {
            List<JSONObject> imgs = entry.getValue();
            imgs.sort(Comparator.comparingInt(o -> o.optInt("visualOrder", 9999)));
            int count = 0;
            for (JSONObject img : imgs) {
                if (count >= 5) break;
                String path = img.optString("path", "");
                if (path.isEmpty()) continue;

                HotelImage hi = HotelImage.builder()
                        .hotelCode(hotelCode)
                        .originPath(path)
                        .imageType("HAB")
                        .roomCode(img.optString("roomCode", null))
                        .visualOrder(img.optInt("visualOrder", 9999))
                        .build();
                toSave.add(hi);
                count++;
            }
        }

        hotelImageRepo.saveAll(toSave);

        // thumbnail 업데이트
        if (thumbnail != null) {
            String thumbUrl = "https://photos.hotelbeds.com/giata/bigger/" + thumbnail;
            hotelInfoRepo.findByHotelCode(hotelCode).ifPresent(h -> {
                h.setThumbnail(thumbUrl);
                hotelInfoRepo.save(h);
            });
        }
    }

    private void importFacilities(int hotelCode, JSONArray facilities) {
        List<HotelFacility> toSave = new ArrayList<>();
        for (int i = 0; i < facilities.length(); i++) {
            JSONObject f = facilities.getJSONObject(i);
            HotelFacility hf = HotelFacility.builder()
                    .hotelCode(hotelCode)
                    .facilityGroup(f.optInt("facilityGroupCode", 0))
                    .facilityCode(f.optInt("facilityCode", 0))
                    .description(getContentString(f, "description"))
                    .timeFrom(f.optString("timeFrom", null))
                    .timeTo(f.optString("timeTo", null))
                    .isFree(f.has("indFee") ? Boolean.valueOf(!f.optBoolean("indFee", true)) : null)
                    .yesOrNo(f.has("indYesOrNo") ? Boolean.valueOf(f.optBoolean("indYesOrNo", false)) : (f.has("indLogic") ? Boolean.valueOf(f.optBoolean("indLogic", false)) : null))
                    .build();

            if (f.has("number")) hf.setValueNumber(BigDecimal.valueOf(f.optDouble("number")));
            if (f.has("distance")) hf.setValueNumber(BigDecimal.valueOf(f.optDouble("distance")));
            if (f.has("amount")) hf.setValueNumber(BigDecimal.valueOf(f.optDouble("amount")));
            if (f.has("currency")) hf.setValueCurrency(f.optString("currency"));

            toSave.add(hf);
        }
        hotelFacilityRepo.saveAll(toSave);
    }

    private void importInterestPoints(int hotelCode, JSONArray points) {
        List<HotelInterestPoint> toSave = new ArrayList<>();
        for (int i = 0; i < points.length(); i++) {
            JSONObject p = points.getJSONObject(i);
            toSave.add(HotelInterestPoint.builder()
                    .hotelCode(hotelCode)
                    .poiName(p.optString("poiName", null))
                    .distance(p.optInt("distance", 0))
                    .facilityCode(p.optInt("facilityCode", 0))
                    .build());
        }
        hotelInterestPointRepo.saveAll(toSave);
    }

    private void importTerminals(int hotelCode, JSONArray terminals) {
        List<HotelTerminal> toSave = new ArrayList<>();
        for (int i = 0; i < terminals.length(); i++) {
            JSONObject t = terminals.getJSONObject(i);
            toSave.add(HotelTerminal.builder()
                    .hotelCode(hotelCode)
                    .terminalCode(t.optString("terminalCode", null))
                    .terminalType(t.optString("terminalType", null))
                    .terminalName(getContentString(t, "name"))
                    .distance(t.optInt("distance", 0))
                    .build());
        }
        hotelTerminalRepo.saveAll(toSave);
    }

    private void importRooms(int hotelCode, JSONArray rooms) {
        List<HotelRoom> roomsToSave = new ArrayList<>();
        List<HotelRoomFacility> facilitiesToSave = new ArrayList<>();

        for (int i = 0; i < rooms.length(); i++) {
            JSONObject r = rooms.getJSONObject(i);
            String roomCode = r.optString("roomCode", "");

            JSONObject type = r.optJSONObject("type");
            JSONObject characteristic = r.optJSONObject("characteristic");

            HotelRoom room = HotelRoom.builder()
                    .hotelCode(hotelCode)
                    .roomCode(roomCode)
                    .roomName(r.optString("description", ""))
                    .roomType(type != null ? type.optString("code") : null)
                    .roomTypeName(type != null ? getContentString(type, "description") : null)
                    .characteristic(characteristic != null ? characteristic.optString("code") : null)
                    .characteristicName(characteristic != null ? getContentString(characteristic, "description") : null)
                    .minPax(r.optInt("minPax", 1))
                    .maxPax(r.optInt("maxPax", 2))
                    .maxAdults(r.optInt("maxAdults", 2))
                    .maxChildren(r.optInt("maxChildren", 0))
                    .availableRooms((int) (Math.random() * 5) + 1)
                    .build();

            // roomFacilities에서 면적 추출
            if (r.has("roomFacilities")) {
                JSONArray rf = r.getJSONArray("roomFacilities");
                for (int j = 0; j < rf.length(); j++) {
                    JSONObject fac = rf.getJSONObject(j);
                    int facCode = fac.optInt("facilityCode", 0);

                    // Room size (facilityCode=295)
                    if (facCode == 295 && fac.has("number")) {
                        room.setRoomSize(BigDecimal.valueOf(fac.optDouble("number")));
                    }

                    facilitiesToSave.add(HotelRoomFacility.builder()
                            .hotelCode(hotelCode)
                            .roomCode(roomCode)
                            .facilityCode(facCode)
                            .description(getContentString(fac, "description"))
                            .yesOrNo(fac.has("indYesOrNo") ? Boolean.valueOf(fac.optBoolean("indYesOrNo", false)) : (fac.has("indLogic") ? Boolean.valueOf(fac.optBoolean("indLogic", false)) : null))
                            .isFree(fac.has("indFee") ? Boolean.valueOf(!fac.optBoolean("indFee", true)) : null)
                            .number(fac.has("number") ? fac.optInt("number") : null)
                            .build());
                }
            }

            roomsToSave.add(room);
        }

        hotelRoomRepo.saveAll(roomsToSave);
        hotelRoomFacilityRepo.saveAll(facilitiesToSave);
    }

    /**
     * search_*.json에서 호텔별 최저가 → cost_price 업데이트
     */
    @Transactional
    public Map<String, Object> importPrices() {
        int updated = 0;
        int roomsUpdated = 0;
        List<String> errors = new ArrayList<>();

        // search 캐시에서 전체 호텔 수 카운트
        int totalHotels = 0;
        List<Path> searchFiles;
        try (Stream<Path> files = Files.list(Path.of(cachePath))) {
            searchFiles = files
                    .filter(p -> p.getFileName().toString().startsWith("search_") && p.toString().endsWith(".json"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            errors.add("Cannot read cache directory: " + e.getMessage());
            return Map.of("updated", 0, "errors", errors);
        }

        // 전체 호텔 수 미리 계산
        for (Path file : searchFiles) {
            try {
                String json = Files.readString(file);
                JSONObject root = new JSONObject(json);
                JSONObject hotels = root.optJSONObject("hotels");
                if (hotels != null && hotels.has("hotels")) {
                    totalHotels += hotels.getJSONArray("hotels").length();
                }
            } catch (Exception e) { /* skip */ }
        }

        // 진행률 시작 (단독 태스크)
        progressHolder.start("importPrices", totalHotels, "가격 업데이트 진행 중");
        log.info("가격 업데이트 시작: search 파일 {}개, 호텔 {}개", searchFiles.size(), totalHotels);

        for (Path file : searchFiles) {
            try {
                String json = Files.readString(file);
                JSONObject root = new JSONObject(json);
                JSONObject hotels = root.optJSONObject("hotels");
                if (hotels == null || !hotels.has("hotels")) continue;

                JSONArray hotelList = hotels.getJSONArray("hotels");
                for (int i = 0; i < hotelList.length(); i++) {
                    progressHolder.increment("importPrices");
                    JSONObject h = hotelList.getJSONObject(i);
                    int code = h.optInt("code", 0);
                    BigDecimal minRate = new BigDecimal(h.optString("minRate", "0"));

                    Optional<HotelInfo> opt = hotelInfoRepo.findByHotelCode(code);
                    if (opt.isPresent() && minRate.compareTo(BigDecimal.ZERO) > 0) {
                        HotelInfo info = opt.get();
                        info.setCostPrice(minRate);
                        info.setCostUpdatedAt(java.time.LocalDateTime.now());
                        hotelInfoRepo.save(info);
                        updated++;
                    }

                    // 객실별 가격도 업데이트
                    if (h.has("rooms")) {
                        JSONArray rooms = h.getJSONArray("rooms");
                        for (int j = 0; j < rooms.length(); j++) {
                            JSONObject room = rooms.getJSONObject(j);
                            String roomCode = room.optString("code", "");
                            if (room.has("rates")) {
                                JSONArray rates = room.getJSONArray("rates");
                                if (rates.length() > 0) {
                                    BigDecimal net = new BigDecimal(rates.getJSONObject(0).optString("net", "0"));
                                    hotelRoomRepo.findByHotelCodeAndRoomCode(code, roomCode)
                                            .ifPresent(r -> {
                                                r.setBaseNetPrice(net);
                                                hotelRoomRepo.save(r);
                                            });
                                    roomsUpdated++;
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                errors.add(file.getFileName().toString() + ": " + e.getMessage());
                log.error("Failed to import prices from {}: {}", file.getFileName(), e.getMessage());
            }
        }

        String msg = "호텔 가격: " + updated + "건 | 객실 가격: " + roomsUpdated + "건";
        progressHolder.finish("importPrices", msg);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("updated", updated);
        result.put("roomsUpdated", roomsUpdated);
        if (!errors.isEmpty()) result.put("errors", errors);
        return result;
    }

    private String getContentString(JSONObject obj, String field) {
        if (!obj.has(field)) return null;
        Object val = obj.get(field);
        if (val instanceof JSONObject) {
            return ((JSONObject) val).optString("content", null);
        }
        if (val instanceof String) {
            return (String) val;
        }
        return null;
    }
}
