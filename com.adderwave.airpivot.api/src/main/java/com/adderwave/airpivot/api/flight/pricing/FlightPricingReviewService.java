package com.adderwave.airpivot.api.flight.pricing;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.adderwave.airpivot.api.flight.fare.FlightRouteFareReviewDto;
import com.adderwave.airpivot.api.flight.fare.FlightRouteFareUpdateRequest;
import com.adderwave.airpivot.api.flight.fare.RouteFare;
import com.adderwave.airpivot.api.flight.fare.RouteFareId;
import com.adderwave.airpivot.api.flight.fare.RouteFareRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlightPricingReviewService {

    private final RouteFareRepository routeFareRepository;
    private final MarginPolicyRepository marginPolicyRepository;

    @Transactional(readOnly = true)
    public List<FlightRouteFareReviewDto> getRouteFares(
            String departure,
            String arrival,
            String airline,
            Boolean policyMissingOnly
    ) {
        return routeFareRepository.findAllByOrderByDepAirportAscArrAirportAscAirlineNameAsc()
                .stream()
                .filter(f -> containsIgnoreCase(f.getDepAirport(), departure))
                .filter(f -> containsIgnoreCase(f.getArrAirport(), arrival))
                .filter(f -> containsIgnoreCase(f.getAirlineName(), airline))
                .map(f -> new FlightRouteFareReviewDto(
                        f.getDepAirport(),
                        f.getArrAirport(),
                        f.getAirlineName(),
                        f.getBaseFare(),
                        marginPolicyRepository.existsById(f.getAirlineName())
                ))
                .filter(dto -> !Boolean.TRUE.equals(policyMissingOnly) || !dto.isPolicyExists())
                .collect(Collectors.toList());
    }

    @Transactional
    public FlightRouteFareReviewDto updateRouteFare(
            String departure,
            String arrival,
            String airline,
            FlightRouteFareUpdateRequest request
    ) {
        if (request == null || request.getBaseFare() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "baseFare는 0보다 커야 합니다.");
        }

        RouteFareId id = new RouteFareId();
        id.setDepAirport(departure);
        id.setArrAirport(arrival);
        id.setAirlineName(airline);

        RouteFare routeFare = routeFareRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 원가 조합을 찾을 수 없습니다."));

        routeFare.setBaseFare(request.getBaseFare());
        routeFareRepository.save(routeFare);

        return new FlightRouteFareReviewDto(
                routeFare.getDepAirport(),
                routeFare.getArrAirport(),
                routeFare.getAirlineName(),
                routeFare.getBaseFare(),
                marginPolicyRepository.existsById(routeFare.getAirlineName())
        );
    }

    @Transactional(readOnly = true)
    public List<FlightMarginPolicyReviewDto> getPolicies(String airline) {
        return marginPolicyRepository.findAllByOrderByAirlineNameAsc()
                .stream()
                .filter(p -> containsIgnoreCase(p.getAirlineName(), airline))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FlightMarginPolicyReviewDto getPolicy(String airlineName) {
        MarginPolicy policy = marginPolicyRepository.findById(airlineName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 항공사 정책을 찾을 수 없습니다."));
        return toDto(policy);
    }

    @Transactional
    public FlightMarginPolicyReviewDto updatePolicy(String airlineName, FlightMarginPolicyReviewDto request) {
        MarginPolicy policy = marginPolicyRepository.findById(airlineName)
                .orElseGet(() -> {
                    MarginPolicy newPolicy = new MarginPolicy();
                    newPolicy.setAirlineName(airlineName);
                    return newPolicy;
                });

        policy.setAirlineName(airlineName);
        policy.setPeakMonths(defaultString(request.getPeakMonths(), ""));
        policy.setOffMon(request.getOffMon());
        policy.setOffTueThu(request.getOffTueThu());
        policy.setOffFriSat(request.getOffFriSat());
        policy.setOffSun(request.getOffSun());
        policy.setPeakMon(request.getPeakMon());
        policy.setPeakTueThu(request.getPeakTueThu());
        policy.setPeakFriSat(request.getPeakFriSat());
        policy.setPeakSun(request.getPeakSun());
        policy.setChildDiscount(request.getChildDiscount());
        policy.setInfantDiscount(request.getInfantDiscount());
        policy.setSpecialMarginsJson(defaultString(request.getSpecialMarginsJson(), "[]"));

        marginPolicyRepository.save(policy);
        return toDto(policy);
    }

    private FlightMarginPolicyReviewDto toDto(MarginPolicy policy) {
        FlightMarginPolicyReviewDto dto = new FlightMarginPolicyReviewDto();
        dto.setAirlineName(policy.getAirlineName());
        dto.setPeakMonths(policy.getPeakMonths());
        dto.setOffMon(policy.getOffMon());
        dto.setOffTueThu(policy.getOffTueThu());
        dto.setOffFriSat(policy.getOffFriSat());
        dto.setOffSun(policy.getOffSun());
        dto.setPeakMon(policy.getPeakMon());
        dto.setPeakTueThu(policy.getPeakTueThu());
        dto.setPeakFriSat(policy.getPeakFriSat());
        dto.setPeakSun(policy.getPeakSun());
        dto.setChildDiscount(policy.getChildDiscount());
        dto.setInfantDiscount(policy.getInfantDiscount());
        dto.setSpecialMarginsJson(policy.getSpecialMarginsJson());
        return dto;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        if (source == null) {
            return false;
        }
        return source.toLowerCase().contains(keyword.trim().toLowerCase());
    }

    private String defaultString(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }
}