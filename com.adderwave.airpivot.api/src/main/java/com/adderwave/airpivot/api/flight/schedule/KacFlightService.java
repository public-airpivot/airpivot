package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import com.adderwave.airpivot.api.flight.inventory.FlightInventorySyncService;
import com.adderwave.airpivot.api.flight.route.RouteMaster;
import com.adderwave.airpivot.api.flight.route.RouteMasterService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KacFlightService {

    private static final String SOURCE_SYSTEM = "KAC";
    private static final String DOMESTIC = "DOMESTIC";
    private static final String INTERNATIONAL = "INTERNATIONAL";
    private static final DateTimeFormatter API_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int REQUEST_GAP_MS = 150;

    private final FlightRepository flightrepo;
    private final RouteMasterService routemaster;
    private final FlightInventorySyncService flightInventorySyncService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${api.kac.key}")
    private String apiKey;

    private final WebClient webclient = WebClient.builder()
            .baseUrl("http://openapi.airport.co.kr/service/rest/FlightScheduleList")
            .exchangeStrategies(ExchangeStrategies.builder()
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                    .build())
            .build();

    /**
     * 기존 단건 호출 유지용
     * schDate 기준으로 해당 시즌 정의를 수집해 적재
     */
    @Transactional
    public int syncDomesticFlights(String schDate, String depCity, String arrCity) {
        LocalDate anchorDate = LocalDate.parse(schDate, API_DATE_FORMAT);
        return syncDomesticFlightsByAnchors(List.of(anchorDate), null, null, depCity, arrCity);
    }

    /**
     * 기존 단건 호출 유지용
     * schDate 기준으로 해당 시즌 정의를 수집해 적재
     */
    @Transactional
    public int syncInternationalFlights(String schDate, String depCity, String arrCity) {
        LocalDate anchorDate = LocalDate.parse(schDate, API_DATE_FORMAT);
        return syncInternationalFlightsByAnchors(List.of(anchorDate), null, null, depCity, arrCity);
    }

    /**
     * 신규: 미래 window를 월별 anchor로 커버하면서 국내선 적재
     */
    @Transactional
    public int syncDomesticFlightsWindow(LocalDate windowStart, LocalDate windowEnd, String depCity, String arrCity) {
        validateWindow(windowStart, windowEnd);
        List<LocalDate> anchorDates = buildMonthlyAnchorDates(windowStart, windowEnd);
        return syncDomesticFlightsByAnchors(anchorDates, windowStart, windowEnd, depCity, arrCity);
    }

    /**
     * 신규: 미래 window를 월별 anchor로 커버하면서 국제선 적재
     */
    @Transactional
    public int syncInternationalFlightsWindow(LocalDate windowStart, LocalDate windowEnd, String depCity, String arrCity) {
        validateWindow(windowStart, windowEnd);
        List<LocalDate> anchorDates = buildMonthlyAnchorDates(windowStart, windowEnd);
        return syncInternationalFlightsByAnchors(anchorDates, windowStart, windowEnd, depCity, arrCity);
    }

    private int syncDomesticFlightsByAnchors(
            List<LocalDate> anchorDates,
            LocalDate filterStart,
            LocalDate filterEnd,
            String depCity,
            String arrCity
    ) {
        try {
            Map<String, JsonNode> uniqueSeasonItems = new LinkedHashMap<>();

            for (LocalDate anchorDate : anchorDates) {
                JsonNode items = requestKacItems("/getDflightScheduleList", anchorDate, depCity, arrCity);
                collectUniqueDomesticItems(items, uniqueSeasonItems);
                pauseQuietly(REQUEST_GAP_MS);
            }

            List<Flight> rawFlights = new ArrayList<>();
            for (JsonNode item : uniqueSeasonItems.values()) {
                rawFlights.addAll(buildDomesticFlights(item, filterStart, filterEnd));
            }

            List<Flight> finalFlights = deduplicateFlights(rawFlights);

            if (filterStart != null && filterEnd != null) {
                flightrepo.deleteBySourceSystemAndDepAirportCodeAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, depCity, arrCity, DOMESTIC, filterStart, filterEnd
                );
            } else if (!finalFlights.isEmpty()) {
                LocalDate minDate = finalFlights.stream()
                        .map(Flight::getFlightDate)
                        .min(Comparator.naturalOrder())
                        .orElse(null);

                LocalDate maxDate = finalFlights.stream()
                        .map(Flight::getFlightDate)
                        .max(Comparator.naturalOrder())
                        .orElse(null);

                flightrepo.deleteBySourceSystemAndDepAirportCodeAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, depCity, arrCity, DOMESTIC, minDate, maxDate
                );
            }

            int inventoryCreatedCount = 0;

            if (!finalFlights.isEmpty()) {
                List<Flight> savedFlights = flightrepo.saveAll(finalFlights);
                inventoryCreatedCount = flightInventorySyncService.ensureInventories(savedFlights);
            }

            System.out.printf(
                    "[KAC][DOMESTIC] %s->%s anchors=%d uniqueSeasons=%d saved=%d inventoryCreated=%d range=%s~%s%n",
                    depCity,
                    arrCity,
                    anchorDates.size(),
                    uniqueSeasonItems.size(),
                    finalFlights.size(),
                    inventoryCreatedCount,
                    filterStart,
                    filterEnd
            );

            return finalFlights.size();

        } catch (Exception e) {
            System.err.println("[KAC][DOMESTIC] " + depCity + "->" + arrCity + " 에러: " + e.getMessage());
            return 0;
        }
    }

    private int syncInternationalFlightsByAnchors(
            List<LocalDate> anchorDates,
            LocalDate filterStart,
            LocalDate filterEnd,
            String depCity,
            String arrCity
    ) {
        try {
            Map<String, JsonNode> uniqueSeasonItems = new LinkedHashMap<>();

            for (LocalDate anchorDate : anchorDates) {
                JsonNode items = requestKacItems("/getIflightScheduleList", anchorDate, depCity, arrCity);
                collectUniqueInternationalItems(items, uniqueSeasonItems);
                pauseQuietly(REQUEST_GAP_MS);
            }

            List<Flight> rawFlights = new ArrayList<>();
            for (JsonNode item : uniqueSeasonItems.values()) {
                rawFlights.addAll(buildInternationalFlights(item, filterStart, filterEnd));
            }

            List<Flight> finalFlights = deduplicateFlights(rawFlights);

            if (filterStart != null && filterEnd != null) {
                flightrepo.deleteBySourceSystemAndDepAirportCodeAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, depCity, arrCity, INTERNATIONAL, filterStart, filterEnd
                );
            } else if (!finalFlights.isEmpty()) {
                LocalDate minDate = finalFlights.stream()
                        .map(Flight::getFlightDate)
                        .min(Comparator.naturalOrder())
                        .orElse(null);

                LocalDate maxDate = finalFlights.stream()
                        .map(Flight::getFlightDate)
                        .max(Comparator.naturalOrder())
                        .orElse(null);

                flightrepo.deleteBySourceSystemAndDepAirportCodeAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, depCity, arrCity, INTERNATIONAL, minDate, maxDate
                );
            }

            int inventoryCreatedCount = 0;

            if (!finalFlights.isEmpty()) {
                List<Flight> savedFlights = flightrepo.saveAll(finalFlights);
                inventoryCreatedCount = flightInventorySyncService.ensureInventories(savedFlights);
            }

            System.out.printf(
                    "[KAC][INTERNATIONAL] %s->%s anchors=%d uniqueSeasons=%d saved=%d inventoryCreated=%d range=%s~%s%n",
                    depCity,
                    arrCity,
                    anchorDates.size(),
                    uniqueSeasonItems.size(),
                    finalFlights.size(),
                    inventoryCreatedCount,
                    filterStart,
                    filterEnd
            );

            return finalFlights.size();

        } catch (Exception e) {
            System.err.println("[KAC][INTERNATIONAL] " + depCity + "->" + arrCity + " 에러: " + e.getMessage());
            return 0;
        }
    }

    private JsonNode requestKacItems(String endpoint, LocalDate anchorDate, String depCity, String arrCity) {
        String uri = String.format(
                "%s?serviceKey=%s&schDate=%s&schDeptCityCode=%s&schArrvCityCode=%s&pageNo=1&numOfRows=1000&_type=json",
                endpoint,
                apiKey,
                anchorDate.format(API_DATE_FORMAT),
                depCity,
                arrCity
        );

        try {
            String response = webclient.get().uri(uri).retrieve().bodyToMono(String.class).block();

            JsonNode root = objectMapper.readTree(response);
            JsonNode header = root.path("response").path("header");
            String resultCode = header.path("resultCode").asText();
            String resultMsg = header.path("resultMsg").asText();

            if (!"00".equals(resultCode)) {
                System.err.printf(
                        "[KAC] API 비정상 응답 endpoint=%s route=%s->%s date=%s code=%s msg=%s%n",
                        endpoint, depCity, arrCity, anchorDate, resultCode, resultMsg
                );
                return MissingNode.getInstance();
            }

            JsonNode bodyNode = root.path("response").path("body");
            if (bodyNode.isMissingNode()) {
                System.err.printf(
                        "[KAC] body 없음 endpoint=%s route=%s->%s date=%s%n",
                        endpoint, depCity, arrCity, anchorDate
                );
                return MissingNode.getInstance();
            }

            return bodyNode.path("items").path("item");

        } catch (Exception e) {
            System.err.printf(
                    "[KAC] 호출 실패 endpoint=%s route=%s->%s date=%s error=%s%n",
                    endpoint, depCity, arrCity, anchorDate, e.getMessage()
            );
            return MissingNode.getInstance();
        }
    }

    private void collectUniqueDomesticItems(JsonNode items, Map<String, JsonNode> target) {
        if (items == null || items.isMissingNode() || items.isNull()) {
            return;
        }

        if (items.isObject()) {
            target.putIfAbsent(buildDomesticSeasonKey(items), items);
            return;
        }

        if (items.isArray()) {
            for (JsonNode item : items) {
                target.putIfAbsent(buildDomesticSeasonKey(item), item);
            }
        }
    }

    private void collectUniqueInternationalItems(JsonNode items, Map<String, JsonNode> target) {
        if (items == null || items.isMissingNode() || items.isNull()) {
            return;
        }

        if (items.isObject()) {
            target.putIfAbsent(buildInternationalSeasonKey(items), items);
            return;
        }

        if (items.isArray()) {
            for (JsonNode item : items) {
                target.putIfAbsent(buildInternationalSeasonKey(item), item);
            }
        }
    }

    private List<Flight> buildDomesticFlights(JsonNode item, LocalDate filterStart, LocalDate filterEnd) {
        List<Flight> scheduleList = new ArrayList<>();

        try {
            LocalDate stDate = parseIsoDate(item.path("domesticStdate").asText());
            LocalDate edDate = parseIsoDate(item.path("domesticEddate").asText());
            LocalTime depTime = parseTime(item.path("domesticStartTime").asText());
            LocalTime arrTime = parseTime(item.path("domesticArrivalTime").asText());

            String depCode = item.path("startcityCode").asText().trim();
            String arrCode = item.path("arrivalcityCode").asText().trim();
            String airline = item.path("airlineKorean").asText().trim();
            String flightNo = item.path("domesticNum").asText().trim();

            for (LocalDate date = stDate; !date.isAfter(edDate); date = date.plusDays(1)) {
                if (!isWithinWindow(date, filterStart, filterEnd)) {
                    continue;
                }

                if (!isFlightDay(date, item, "domestic")) {
                    continue;
                }

                Flight flight = new Flight();
                flight.setSourceSystem(SOURCE_SYSTEM);
                flight.setAirline(airline);
                flight.setFlightNo(flightNo);
                flight.setDepAirportCode(depCode);
                flight.setArrAirportCode(arrCode);
                flight.setFlightType(DOMESTIC);
                flight.setFlightDate(date);
                flight.setDeptime(LocalDateTime.of(date, depTime));

                LocalDate arrivalDate = arrTime.isBefore(depTime) ? date.plusDays(1) : date;
                flight.setArrTime(LocalDateTime.of(arrivalDate, arrTime));
                flight.setSellable(true);

                scheduleList.add(flight);
            }

        } catch (Exception e) {
            System.err.println("⚠️ 불량 데이터 건너뜀 (국내선): " + item.path("domesticNum").asText() + " - " + e.getMessage());
        }

        return scheduleList;
    }

    private List<Flight> buildInternationalFlights(JsonNode item, LocalDate filterStart, LocalDate filterEnd) {
        List<Flight> scheduleList = new ArrayList<>();

        try {
            LocalDate stDate = parseIsoDate(item.path("internationalStdate").asText());
            LocalDate edDate = parseIsoDate(item.path("internationalEddate").asText());
            String ioType = item.path("internationalIoType").asText().trim();
            LocalTime apiTime = parseTime(item.path("internationalTime").asText());

            String airportCode = item.path("airportCode").asText().trim();
            String cityCode = item.path("cityCode").asText().trim();

            String actualDep = "OUT".equalsIgnoreCase(ioType) ? airportCode : cityCode;
            String actualArr = "OUT".equalsIgnoreCase(ioType) ? cityCode : airportCode;

            RouteMaster route = routemaster.getOrSaveQurantineRoute(actualDep, actualArr);
            ZoneId depZone = ZoneId.of(route.getDepZoneId());
            ZoneId arrZone = ZoneId.of(route.getArrZoneId());

            String airline = item.path("airlineKorean").asText().trim();
            String flightNo = item.path("internationalNum").asText().trim();

            for (LocalDate date = stDate; !date.isAfter(edDate); date = date.plusDays(1)) {
                if (!isWithinWindow(date, filterStart, filterEnd)) {
                    continue;
                }

                if (!isFlightDay(date, item, "international")) {
                    continue;
                }

                Flight flight = new Flight();
                flight.setSourceSystem(SOURCE_SYSTEM);
                flight.setAirline(airline);
                flight.setFlightNo(flightNo);
                flight.setDepAirportCode(actualDep);
                flight.setArrAirportCode(actualArr);
                flight.setFlightType(INTERNATIONAL);
                flight.setFlightDate(date);
                flight.setSellable(route.isVerified());

                ZonedDateTime depZdt;
                ZonedDateTime arrZdt;

                if ("OUT".equalsIgnoreCase(ioType)) {
                    depZdt = ZonedDateTime.of(date, apiTime, depZone);
                    arrZdt = depZdt.plusMinutes(route.getDurationMinutes()).withZoneSameInstant(arrZone);
                } else {
                    arrZdt = ZonedDateTime.of(date, apiTime, arrZone);
                    depZdt = arrZdt.minusMinutes(route.getDurationMinutes()).withZoneSameInstant(depZone);
                }

                flight.setDeptime(depZdt.toLocalDateTime());
                flight.setArrTime(arrZdt.toLocalDateTime());
                scheduleList.add(flight);
            }

        } catch (Exception e) {
            System.err.println("⚠️ 불량 데이터 건너뜀 (국제선): " + item.path("internationalNum").asText() + " - " + e.getMessage());
        }

        return scheduleList;
    }

    private List<Flight> deduplicateFlights(List<Flight> flights) {
        Map<String, Flight> dedup = new LinkedHashMap<>();

        for (Flight flight : flights) {
            String key = String.join("|",
                    flight.getSourceSystem(),
                    nullToEmpty(flight.getFlightType()),
                    nullToEmpty(flight.getAirline()),
                    nullToEmpty(flight.getFlightNo()),
                    nullToEmpty(flight.getDepAirportCode()),
                    nullToEmpty(flight.getArrAirportCode()),
                    String.valueOf(flight.getFlightDate()),
                    String.valueOf(flight.getDeptime()),
                    String.valueOf(flight.getArrTime())
            );

            dedup.putIfAbsent(key, flight);
        }

        return new ArrayList<>(dedup.values());
    }

    private List<LocalDate> buildMonthlyAnchorDates(LocalDate windowStart, LocalDate windowEnd) {
        Set<LocalDate> anchors = new LinkedHashSet<>();
        anchors.add(windowStart);

        LocalDate cursor = windowStart.withDayOfMonth(1);
        if (cursor.isBefore(windowStart)) {
            cursor = cursor.plusMonths(1);
        }

        while (!cursor.isAfter(windowEnd)) {
            anchors.add(cursor);
            cursor = cursor.plusMonths(1);
        }

        anchors.add(windowEnd);
        return new ArrayList<>(anchors);
    }

    private boolean isWithinWindow(LocalDate date, LocalDate filterStart, LocalDate filterEnd) {
        if (filterStart != null && date.isBefore(filterStart)) {
            return false;
        }
        if (filterEnd != null && date.isAfter(filterEnd)) {
            return false;
        }
        return true;
    }

    private boolean isFlightDay(LocalDate date, JsonNode item, String prefix) {
        String flag = "N";

        switch (date.getDayOfWeek()) {
            case MONDAY:
                flag = item.path(prefix + "Mon").asText();
                break;
            case TUESDAY:
                flag = item.path(prefix + "Tue").asText();
                break;
            case WEDNESDAY:
                flag = item.path(prefix + "Wed").asText();
                break;
            case THURSDAY:
                flag = item.path(prefix + "Thu").asText();
                break;
            case FRIDAY:
                flag = item.path(prefix + "Fri").asText();
                break;
            case SATURDAY:
                flag = item.path(prefix + "Sat").asText();
                break;
            case SUNDAY:
                flag = item.path(prefix + "Sun").asText();
                break;
        }

        return "Y".equalsIgnoreCase(flag);
    }

    private LocalDate parseIsoDate(String value) {
        String text = value == null ? "" : value.trim();
        if (text.length() >= 10) {
            text = text.substring(0, 10);
        }
        return LocalDate.parse(text);
    }

    private LocalTime parseTime(String timeStr) {
        String padded = String.format("%4s", timeStr == null ? "" : timeStr.trim()).replace(' ', '0');
        return LocalTime.parse(padded, DateTimeFormatter.ofPattern("HHmm"));
    }

    private String buildDomesticSeasonKey(JsonNode item) {
        return String.join("|",
                nullToEmpty(item.path("airlineKorean").asText()).trim(),
                nullToEmpty(item.path("domesticNum").asText()).trim(),
                nullToEmpty(item.path("startcityCode").asText()).trim(),
                nullToEmpty(item.path("arrivalcityCode").asText()).trim(),
                safeDateText(item.path("domesticStdate").asText()),
                safeDateText(item.path("domesticEddate").asText()),
                nullToEmpty(item.path("domesticStartTime").asText()).trim(),
                nullToEmpty(item.path("domesticArrivalTime").asText()).trim()
        );
    }

    private String buildInternationalSeasonKey(JsonNode item) {
        return String.join("|",
                nullToEmpty(item.path("airlineKorean").asText()).trim(),
                nullToEmpty(item.path("internationalNum").asText()).trim(),
                nullToEmpty(item.path("internationalIoType").asText()).trim(),
                nullToEmpty(item.path("airportCode").asText()).trim(),
                nullToEmpty(item.path("cityCode").asText()).trim(),
                safeDateText(item.path("internationalStdate").asText()),
                safeDateText(item.path("internationalEddate").asText()),
                nullToEmpty(item.path("internationalTime").asText()).trim()
        );
    }

    private String safeDateText(String value) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        return text.length() >= 10 ? text.substring(0, 10) : text;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private void validateWindow(LocalDate windowStart, LocalDate windowEnd) {
        if (windowStart == null || windowEnd == null) {
            throw new IllegalArgumentException("windowStart/windowEnd 는 null 이면 안 됩니다.");
        }
        if (windowEnd.isBefore(windowStart)) {
            throw new IllegalArgumentException("windowEnd 는 windowStart 보다 빠를 수 없습니다.");
        }
    }

    private void pauseQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}