package com.adderwave.airpivot.api.flight.inventory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlightInventorySyncService {

    private static final int BACKFILL_PAGE_SIZE = 5000;

    private final FlightRepository flightRepository;
    private final FlightInventoryRepository flightInventoryRepository;
    private final FlightInventoryPolicyService flightInventoryPolicyService;

    @Transactional
    public int ensureInventoriesByDate(LocalDate flightDate) {
        List<Flight> flights = flightRepository.findByFlightDateOrderByDeptimeAsc(flightDate);
        return ensureInventories(flights);
    }

    @Transactional
    public int ensureInventoriesBetween(LocalDate fromDate, LocalDate toDate) {
        int createdCount = 0;

        LocalDate current = fromDate;
        while (!current.isAfter(toDate)) {
            createdCount += ensureInventoriesByDate(current);
            current = current.plusDays(1);
        }

        return createdCount;
    }

    @Transactional
    public int ensureInventories(List<Flight> flights) {
        if (flights == null || flights.isEmpty()) {
            return 0;
        }

        List<Long> flightIds = flights.stream()
                .map(Flight::getId)
                .toList();

        Set<Long> existingIds = new HashSet<>(flightInventoryRepository.findExistingFlightIds(flightIds));
        List<FlightInventory> toCreate = new ArrayList<>();

        for (Flight flight : flights) {
            if (existingIds.contains(flight.getId())) {
                continue;
            }

            FlightInventory inventory = new FlightInventory();
            inventory.setFlightId(flight.getId());
            inventory.setTotalSeats(flightInventoryPolicyService.resolveDefaultTotalSeats(flight));
            inventory.setReservedSeats(0);
            inventory.setHeldSeats(0);
            inventory.setStopSale("N");
            toCreate.add(inventory);
        }

        if (!toCreate.isEmpty()) {
            flightInventoryRepository.saveAll(toCreate);
        }

        return toCreate.size();
    }

    @Transactional
    public int backfillAllCurrentSchedules() {
        int totalCreated = 0;
        int page = 0;

        while (true) {
            Page<Flight> flightPage = flightRepository.findAllByOrderByIdAsc(PageRequest.of(page, BACKFILL_PAGE_SIZE));

            if (flightPage.isEmpty()) {
                break;
            }

            totalCreated += ensureInventories(flightPage.getContent());

            if (!flightPage.hasNext()) {
                break;
            }

            page++;
        }

        return totalCreated;
    }
}