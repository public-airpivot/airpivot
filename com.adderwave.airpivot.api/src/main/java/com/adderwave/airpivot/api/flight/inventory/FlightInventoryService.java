package com.adderwave.airpivot.api.flight.inventory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlightInventoryService {

    private final FlightRepository flightRepository;
    private final FlightInventoryRepository flightInventoryRepository;
    private final FlightInventoryPolicyService flightInventoryPolicyService;

    @Transactional
    public List<FlightInventoryAdminRowDto> getInventoryRows(
            String date,
            String departure,
            String arrival,
            String airline
    ) {
        List<Flight> flights = findFilteredFlights(date, departure, arrival, airline);
        EnsureInventoryResult ensureResult = ensureInventories(flights);

        List<FlightInventoryAdminRowDto> result = new ArrayList<>();
        for (Flight flight : flights) {
            FlightInventory inventory = ensureResult.inventoryMap.get(flight.getId());

            result.add(new FlightInventoryAdminRowDto(
                    flight.getId(),
                    flight.getAirline(),
                    flight.getFlightNo(),
                    flight.getDepAirportCode(),
                    flight.getArrAirportCode(),
                    flight.getFlightDate(),
                    flight.getDeptime(),
                    flight.getArrTime(),
                    inventory.getTotalSeats(),
                    inventory.getReservedSeats(),
                    inventory.getHeldSeats(),
                    inventory.getAvailableSeats(),
                    inventory.getStopSale(),
                    resolveBookingStatus(inventory)
            ));
        }

        return result;
    }

    @Transactional
    public void saveInventory(Long flightId, FlightInventorySaveRequest request) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 항공편입니다."));

        FlightInventory inventory = flightInventoryRepository.findById(flightId)
                .orElseGet(() -> createDefaultInventory(flight));

        validateTotalSeats(request.getTotalSeats(), inventory);

        inventory.setTotalSeats(request.getTotalSeats());
        inventory.setStopSale(normalizeStopSale(request.getStopSale(), inventory.getStopSale()));

        flightInventoryRepository.save(inventory);
    }

    @Transactional
    public FlightInventoryBulkResultDto bulkInitialize(FlightInventoryBulkCreateRequest request) {
        List<Flight> flights = findFilteredFlights(
                request.getDate(),
                request.getDeparture(),
                request.getArrival(),
                request.getAirline()
        );

        EnsureInventoryResult result = ensureInventories(flights);

        return new FlightInventoryBulkResultDto(
                flights.size(),
                result.createdCount,
                0,
                "누락 재고 자동 생성 완료"
        );
    }

    @Transactional
    public FlightInventoryBulkResultDto bulkUpdate(FlightInventoryBulkUpdateRequest request) {
        if (request.getTotalSeats() == null && (request.getStopSale() == null || request.getStopSale().isBlank())) {
            throw new IllegalArgumentException("일괄 수정할 값이 없습니다.");
        }

        List<Flight> flights = findFilteredFlights(
                request.getDate(),
                request.getDeparture(),
                request.getArrival(),
                request.getAirline()
        );

        EnsureInventoryResult ensureResult = ensureInventories(flights);

        int updatedCount = 0;

        for (Flight flight : flights) {
            FlightInventory inventory = ensureResult.inventoryMap.get(flight.getId());

            if (request.getTotalSeats() != null) {
                validateTotalSeats(request.getTotalSeats(), inventory);
                inventory.setTotalSeats(request.getTotalSeats());
            }

            if (request.getStopSale() != null && !request.getStopSale().isBlank()) {
                inventory.setStopSale(normalizeStopSale(request.getStopSale(), inventory.getStopSale()));
            }

            flightInventoryRepository.save(inventory);
            updatedCount++;
        }

        return new FlightInventoryBulkResultDto(
                flights.size(),
                ensureResult.createdCount,
                updatedCount,
                "일괄 수정 완료"
        );
    }

    private List<Flight> findFilteredFlights(
            String date,
            String departure,
            String arrival,
            String airline
    ) {
        LocalDate flightDate = LocalDate.parse(date);
        List<Flight> flights = flightRepository.findByFlightDateOrderByDeptimeAsc(flightDate);

        List<Flight> result = new ArrayList<>();
        for (Flight flight : flights) {
            if (!matchDeparture(flight, departure)) continue;
            if (!matchArrival(flight, arrival)) continue;
            if (!matchAirline(flight, airline)) continue;
            result.add(flight);
        }

        return result;
    }

    private boolean matchDeparture(Flight flight, String departure) {
        if (departure == null || departure.isBlank()) {
            return true;
        }
        return departure.trim().equalsIgnoreCase(flight.getDepAirportCode());
    }

    private boolean matchArrival(Flight flight, String arrival) {
        if (arrival == null || arrival.isBlank()) {
            return true;
        }
        return arrival.trim().equalsIgnoreCase(flight.getArrAirportCode());
    }

    private boolean matchAirline(Flight flight, String airline) {
        if (airline == null || airline.isBlank()) {
            return true;
        }
        String keyword = airline.trim().toLowerCase();
        String rawAirline = flight.getAirline() == null ? "" : flight.getAirline().toLowerCase();
        return rawAirline.contains(keyword);
    }

    private EnsureInventoryResult ensureInventories(List<Flight> flights) {
        Map<Long, FlightInventory> inventoryMap = new LinkedHashMap<>();
        List<FlightInventory> existing = flightInventoryRepository.findAllById(
                flights.stream().map(Flight::getId).toList()
        );

        for (FlightInventory inventory : existing) {
            inventoryMap.put(inventory.getFlightId(), inventory);
        }

        List<FlightInventory> toCreate = new ArrayList<>();

        for (Flight flight : flights) {
            if (!inventoryMap.containsKey(flight.getId())) {
                FlightInventory created = createDefaultInventory(flight);
                toCreate.add(created);
                inventoryMap.put(flight.getId(), created);
            }
        }

        if (!toCreate.isEmpty()) {
            flightInventoryRepository.saveAll(toCreate);
        }

        return new EnsureInventoryResult(inventoryMap, toCreate.size());
    }

    private FlightInventory createDefaultInventory(Flight flight) {
        FlightInventory inventory = new FlightInventory();
        inventory.setFlightId(flight.getId());
        inventory.setTotalSeats(flightInventoryPolicyService.resolveDefaultTotalSeats(flight));
        inventory.setReservedSeats(0);
        inventory.setHeldSeats(0);
        inventory.setStopSale("N");
        return inventory;
    }

    private void validateTotalSeats(int totalSeats, FlightInventory inventory) {
        int minimum = inventory.getReservedSeats() + inventory.getHeldSeats();
        if (totalSeats < minimum) {
            throw new IllegalArgumentException(
                    "총 좌석 수는 예약좌석(" + inventory.getReservedSeats() + ") + 홀드좌석(" + inventory.getHeldSeats() + ") 보다 작을 수 없습니다."
            );
        }
    }

    private String normalizeStopSale(String stopSale, String currentValue) {
        if (stopSale == null || stopSale.isBlank()) {
            return currentValue == null ? "N" : currentValue;
        }
        return "Y".equalsIgnoreCase(stopSale) ? "Y" : "N";
    }

    private String resolveBookingStatus(FlightInventory inventory) {
        if ("Y".equalsIgnoreCase(inventory.getStopSale())) {
            return "판매 중지";
        }
        if (inventory.getAvailableSeats() <= 0) {
            return "매진";
        }
        return "예약 가능";
    }

    private static class EnsureInventoryResult {
        private final Map<Long, FlightInventory> inventoryMap;
        private final int createdCount;

        private EnsureInventoryResult(Map<Long, FlightInventory> inventoryMap, int createdCount) {
            this.inventoryMap = inventoryMap;
            this.createdCount = createdCount;
        }
    }
}