package com.adderwave.airpivot.api.flight.pricing;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.airline.AirlineMaster;
import com.adderwave.airpivot.api.flight.airline.AirlineResolveService;
import com.adderwave.airpivot.api.flight.fare.RouteFare;
import com.adderwave.airpivot.api.flight.fare.RouteFareRepository;
import com.adderwave.airpivot.api.flight.inventory.FlightInventory;
import com.adderwave.airpivot.api.flight.inventory.FlightInventoryRepository;
import com.adderwave.airpivot.api.flight.route.RouteMaster;
import com.adderwave.airpivot.api.flight.route.RouteMasterRepository;
import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final MarginPolicyRepository marginRepo;
    private final RouteFareRepository fareRepo;
    private final AirlineResolveService airlineResolveService;
    private final RouteMasterRepository routeMasterRepository;
    private final FlightInventoryRepository flightInventoryRepository;

    public List<FlightResponseDto> calculateFares(List<Flight> schedules) {
        return schedules.stream()
                .map(this::toDtoIfPriceReady)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private FlightResponseDto toDtoIfPriceReady(Flight flight) {
        Optional<AirlineMaster> resolvedAirline = airlineResolveService.resolve(flight.getAirline());
        if (resolvedAirline.isEmpty()) {
            return null;
        }

        String canonicalAirlineName = resolvedAirline.get().getAirlineName();

        Optional<RouteFare> fareEntity = fareRepo.findByDepAirportAndArrAirportAndAirlineName(
                flight.getDepAirportCode(),
                flight.getArrAirportCode(),
                canonicalAirlineName
        );

        Optional<MarginPolicy> policyEntity = marginRepo.findById(canonicalAirlineName);

        if (fareEntity.isEmpty() || policyEntity.isEmpty()) {
            return null;
        }

        RouteFare fare = fareEntity.get();
        MarginPolicy policy = policyEntity.get();

        Optional<RouteMaster> routeEntity = routeMasterRepository.findByDepAirportAndArrAirport(
                flight.getDepAirportCode(),
                flight.getArrAirportCode()
        );

        String depZoneId = routeEntity
                .map(RouteMaster::getDepZoneId)
                .filter(zone -> zone != null && !zone.isBlank())
                .orElse("UTC");

        String arrZoneId = routeEntity
                .map(RouteMaster::getArrZoneId)
                .filter(zone -> zone != null && !zone.isBlank())
                .orElse("UTC");

        int durationMinutes = routeEntity
                .map(RouteMaster::getDurationMinutes)
                .filter(duration -> duration != null && duration > 0)
                .orElseGet(() -> calculateDurationFromSchedule(flight));

        int baseFare = fare.getBaseFare();

        LocalDate date = flight.getFlightDate();
        String currentMonth = String.format("%02d", date.getMonthValue());
        int dayOfWeek = date.getDayOfWeek().getValue();

        boolean isPeak = false;
        if (policy.getPeakMonths() != null && !policy.getPeakMonths().isBlank()) {
            String[] months = policy.getPeakMonths().split(",");
            for (String month : months) {
                if (currentMonth.equals(month.trim())) {
                    isPeak = true;
                    break;
                }
            }
        }

        double margin;
        if (isPeak) {
            if (dayOfWeek == 1) {
                margin = policy.getPeakMon();
            } else if (dayOfWeek >= 2 && dayOfWeek <= 4) {
                margin = policy.getPeakTueThu();
            } else if (dayOfWeek == 5 || dayOfWeek == 6) {
                margin = policy.getPeakFriSat();
            } else {
                margin = policy.getPeakSun();
            }
        } else {
            if (dayOfWeek == 1) {
                margin = policy.getOffMon();
            } else if (dayOfWeek >= 2 && dayOfWeek <= 4) {
                margin = policy.getOffTueThu();
            } else if (dayOfWeek == 5 || dayOfWeek == 6) {
                margin = policy.getOffFriSat();
            } else {
                margin = policy.getOffSun();
            }
        }

        int adultPrice = (int) Math.round(baseFare * (1 + margin / 100.0));
        int childPrice = (int) Math.round(adultPrice * (1 - policy.getChildDiscount() / 100.0));
        int infantPrice = (int) Math.round(adultPrice * (1 - policy.getInfantDiscount() / 100.0));
        
        FlightInventory inventory = flightInventoryRepository.findById(flight.getId()).orElse(null);
        
        int availableSeats = 0;
        String stopSale = "N";
        String bookingStatus = "매진";
        
        if(inventory != null) {
        	availableSeats = inventory.getAvailableSeats();
        	stopSale = inventory.getStopSale();
        }
        if("Y".equalsIgnoreCase(stopSale)) {
        	bookingStatus = "판매 중지";
        } else if (availableSeats <= 0) {
        	bookingStatus = "매진";
        } else {
        	bookingStatus = "예약 가능";
        }

        return new FlightResponseDto(
                flight.getId(),
                canonicalAirlineName,
                flight.getFlightNo(),
                flight.getDepAirportCode(),
                flight.getArrAirportCode(),
                flight.getFlightDate(),
                flight.getDeptime(),
                flight.getArrTime(),
                depZoneId,
                arrZoneId,
                adultPrice,
                childPrice,
                infantPrice,
                durationMinutes,
                availableSeats,
                stopSale,
                bookingStatus
        );
    }

    private int calculateDurationFromSchedule(Flight flight) {
        if (flight.getDeptime() == null || flight.getArrTime() == null) {
            return 0;
        }

        long minutes = Duration.between(flight.getDeptime(), flight.getArrTime()).toMinutes();

        if (minutes <= 0) {
            return 0;
        }

        return (int) minutes;
    }
}