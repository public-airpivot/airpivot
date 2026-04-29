package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IiacFlightService {

    private static final String SOURCE_SYSTEM = "IIAC";

    private final FlightRepository flightRepository;
    private final RouteMasterService routeMasterService;
    private final FlightInventorySyncService flightInventorySyncService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${api.kac.key}")
    private String apiKey;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("http://apis.data.go.kr/B551177/StatusOfPaxFltSched")
            .exchangeStrategies(ExchangeStrategies.builder()
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                    .build())
            .build();

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Transactional
    public void syncDepartures() {
        String uri = String.format("/getPaxFltSchedDeparturesDeOdp?serviceKey=%s&pageNo=1&numOfRows=3000&type=json", apiKey);

        try {
            String response = webClient.get().uri(uri).retrieve().bodyToMono(String.class).block();
            JsonNode items = objectMapper.readTree(response).path("response").path("body").path("items");

            List<Flight> scheduleList = new ArrayList<>();
            Set<String> uniqueKeys = new HashSet<>();

            if (items.isArray()) {
                for (JsonNode item : items) {

                    if (!"Master".equalsIgnoreCase(item.path("codeshare").asText())) {
                        continue;
                    }

                    String depCode = "ICN";
                    String arrCode = item.path("airportcode").asText().trim();
                    LocalDate stDate = LocalDate.parse(item.path("firstdate").asText(), DATE_FORMATTER);
                    LocalDate edDate = LocalDate.parse(item.path("lastdate").asText(), DATE_FORMATTER);
                    LocalTime apiTime = parseTime(item.path("st").asText());

                    RouteMaster route = routeMasterService.getOrSaveQurantineRoute(depCode, arrCode);
                    ZoneId depZone = ZoneId.of(route.getDepZoneId());
                    ZoneId arrZone = ZoneId.of(route.getArrZoneId());

                    for (LocalDate date = stDate; !date.isAfter(edDate); date = date.plusDays(1)) {
                        if (isFlightDay(date, item)) {
                            Flight flight = new Flight();
                            flight.setSourceSystem(SOURCE_SYSTEM);
                            flight.setAirline(item.path("airline").asText().trim());
                            flight.setFlightNo(item.path("flightid").asText().trim());
                            flight.setDepAirportCode(depCode);
                            flight.setArrAirportCode(arrCode);
                            flight.setFlightType("INTERNATIONAL");
                            flight.setFlightDate(date);
                            flight.setSellable(route.isVerified());

                            ZonedDateTime depZdt = ZonedDateTime.of(date, apiTime, depZone);
                            ZonedDateTime arrZdt = depZdt.plusMinutes(route.getDurationMinutes()).withZoneSameInstant(arrZone);

                            flight.setDeptime(depZdt.toLocalDateTime());
                            flight.setArrTime(arrZdt.toLocalDateTime());

                            String uniqueKey = SOURCE_SYSTEM + "_" + flight.getFlightNo() + "_"
                                    + flight.getFlightDate() + "_" + flight.getDepAirportCode() + "_"
                                    + flight.getArrAirportCode() + "_" + flight.getDeptime() + "_" + flight.getArrTime();

                            if (uniqueKeys.add(uniqueKey)) {
                                scheduleList.add(flight);
                            }
                        }
                    }
                }
            }

            int inventoryCreatedCount = 0;

            if (!scheduleList.isEmpty()) {
                LocalDate minDate = scheduleList.stream().map(Flight::getFlightDate).min(Comparator.naturalOrder()).orElse(null);
                LocalDate maxDate = scheduleList.stream().map(Flight::getFlightDate).max(Comparator.naturalOrder()).orElse(null);

                flightRepository.deleteBySourceSystemAndDepAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, "ICN", "INTERNATIONAL", minDate, maxDate
                );

                flightRepository.flush();

                List<Flight> savedFlights = flightRepository.saveAll(scheduleList);
                inventoryCreatedCount = flightInventorySyncService.ensureInventories(savedFlights);
            }

            System.out.println("IIAC 출발편 정상 적재 완료 (총 " + scheduleList.size() + "건 DB 저장됨, inventory 생성 " + inventoryCreatedCount + "건)");

        } catch (Exception e) {
            System.err.println("IIAC 출발편 에러: " + e.getMessage());
        }
    }

    @Transactional
    public void syncArrivals() {
        String uri = String.format("/getPaxFltSchedArrivalsDeOdp?serviceKey=%s&pageNo=1&numOfRows=3000&type=json", apiKey);

        try {
            String response = webClient.get().uri(uri).retrieve().bodyToMono(String.class).block();
            JsonNode items = objectMapper.readTree(response).path("response").path("body").path("items");

            List<Flight> scheduleList = new ArrayList<>();
            Set<String> uniqueKeys = new HashSet<>();

            if (items.isArray()) {
                for (JsonNode item : items) {
                    if (!"Master".equalsIgnoreCase(item.path("codeshare").asText())) {
                        continue;
                    }

                    String depCode = item.path("airportcode").asText().trim();
                    String arrCode = "ICN";
                    LocalDate stDate = LocalDate.parse(item.path("firstdate").asText(), DATE_FORMATTER);
                    LocalDate edDate = LocalDate.parse(item.path("lastdate").asText(), DATE_FORMATTER);
                    LocalTime apiTime = parseTime(item.path("st").asText());

                    RouteMaster route = routeMasterService.getOrSaveQurantineRoute(depCode, arrCode);
                    ZoneId depZone = ZoneId.of(route.getDepZoneId());
                    ZoneId arrZone = ZoneId.of(route.getArrZoneId());

                    for (LocalDate date = stDate; !date.isAfter(edDate); date = date.plusDays(1)) {
                        if (isFlightDay(date, item)) {
                            Flight flight = new Flight();
                            flight.setSourceSystem(SOURCE_SYSTEM);
                            flight.setAirline(item.path("airline").asText().trim());
                            flight.setFlightNo(item.path("flightid").asText().trim());
                            flight.setDepAirportCode(depCode);
                            flight.setArrAirportCode(arrCode);
                            flight.setFlightType("INTERNATIONAL");
                            flight.setFlightDate(date);
                            flight.setSellable(route.isVerified());

                            ZonedDateTime arrZdt = ZonedDateTime.of(date, apiTime, arrZone);
                            ZonedDateTime depZdt = arrZdt.minusMinutes(route.getDurationMinutes()).withZoneSameInstant(depZone);

                            flight.setDeptime(depZdt.toLocalDateTime());
                            flight.setArrTime(arrZdt.toLocalDateTime());

                            String uniqueKey = SOURCE_SYSTEM + "_" + flight.getFlightNo() + "_"
                                    + flight.getFlightDate() + "_" + flight.getDepAirportCode() + "_"
                                    + flight.getArrAirportCode() + "_" + flight.getDeptime() + "_" + flight.getArrTime();

                            if (uniqueKeys.add(uniqueKey)) {
                                scheduleList.add(flight);
                            }
                        }
                    }
                }
            }

            int inventoryCreatedCount = 0;

            if (!scheduleList.isEmpty()) {
                LocalDate minDate = scheduleList.stream().map(Flight::getFlightDate).min(Comparator.naturalOrder()).orElse(null);
                LocalDate maxDate = scheduleList.stream().map(Flight::getFlightDate).max(Comparator.naturalOrder()).orElse(null);

                flightRepository.deleteBySourceSystemAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
                        SOURCE_SYSTEM, "ICN", "INTERNATIONAL", minDate, maxDate
                );

                flightRepository.flush();

                List<Flight> savedFlights = flightRepository.saveAll(scheduleList);
                inventoryCreatedCount = flightInventorySyncService.ensureInventories(savedFlights);
            }

            System.out.println("IIAC 도착편 정상 적재 완료 (총 " + scheduleList.size() + "건 DB 저장됨, inventory 생성 " + inventoryCreatedCount + "건)");

        } catch (Exception e) {
            System.err.println("IIAC 도착편 에러: " + e.getMessage());
        }
    }

    private boolean isFlightDay(LocalDate date, JsonNode item) {
        String flag = "N";
        switch (date.getDayOfWeek()) {
            case MONDAY: flag = item.path("monday").asText(); break;
            case TUESDAY: flag = item.path("tuesday").asText(); break;
            case WEDNESDAY: flag = item.path("wednesday").asText(); break;
            case THURSDAY: flag = item.path("thursday").asText(); break;
            case FRIDAY: flag = item.path("friday").asText(); break;
            case SATURDAY: flag = item.path("saturday").asText(); break;
            case SUNDAY: flag = item.path("sunday").asText(); break;
        }
        return "Y".equalsIgnoreCase(flag);
    }

    private LocalTime parseTime(String timeStr) {
        String padded = String.format("%4s", timeStr).replace(' ', '0');
        return LocalTime.parse(padded, DateTimeFormatter.ofPattern("HHmm"));
    }
}