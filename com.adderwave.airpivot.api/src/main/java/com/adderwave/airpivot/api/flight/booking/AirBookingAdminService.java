package com.adderwave.airpivot.api.flight.booking;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirBookingAdminService {

    private final AirBookingRepository airBookingRepository;
    private final AirBookingSegmentRepository airBookingSegmentRepository;
    private final AirBookingPassengerRepository airBookingPassengerRepository;
    private final FlightRepository flightRepository;
    private final AirBookingService airBookingService;


    public List<AirBookingAdminListRowResponse> searchBookings(
            String bookingCode,
            String memberId,
            String bookingStatus,
            String fromDate,
            String toDate,
            int limit
    ) {
        String normalizedBookingCode = normalize(bookingCode);
        String normalizedMemberId = normalize(memberId);
        String normalizedStatus = normalize(bookingStatus);

        LocalDateTime fromDateTime = parseStartDate(fromDate);
        LocalDateTime toDateTime = parseEndDateExclusive(toDate);

        int safeLimit = Math.max(1, Math.min(limit, 300));

        List<AirBooking> bookings = airBookingRepository.searchAdminBookings(
                normalizedBookingCode,
                normalizedMemberId,
                normalizedStatus,
                fromDateTime,
                toDateTime,
                PageRequest.of(0, safeLimit)
        );

        return bookings.stream()
                .map(this::toListRow)
                .toList();
    }

    public AirBookingAdminDetailResponse getBookingDetail(String bookingCode) {
        AirBooking booking = airBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("예약이 없습니다."));

        List<AirBookingSegment> segments = airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());
        List<AirBookingPassenger> passengers = airBookingPassengerRepository.findByBookingIdOrderByPassengerIdAsc(booking.getBookingId());

        AirBookingSegmentResponse outboundSegment = null;
        AirBookingSegmentResponse inboundSegment = null;

        for (AirBookingSegment segment : segments) {
            AirBookingSegmentResponse response = buildSegmentResponse(segment);
            if ("OUTBOUND".equals(segment.getDirection())) {
                outboundSegment = response;
            } else if ("INBOUND".equals(segment.getDirection())) {
                inboundSegment = response;
            }
        }

        List<AirBookingPassengerResponse> passengerResponses = passengers.stream()
                .map(p -> new AirBookingPassengerResponse(
                        p.getPassengerType(),
                        p.getLastName(),
                        p.getFirstName(),
                        p.getBirthDate(),
                        p.getGender()
                ))
                .toList();

        return new AirBookingAdminDetailResponse(
                booking.getBookingCode(),
                booking.getMemberId(),
                booking.getTripType(),
                booking.getBookingStatus(),
                booking.getAdultCount(),
                booking.getChildCount(),
                booking.getInfantCount(),
                booking.getTotalPrice(),
                booking.getHoldExpiresAt(),
                booking.getBookerName(),
                booking.getBookerPhone(),
                booking.getBookerEmail(),
                booking.getCreatedAt(),
                booking.getUpdatedAt(),
                outboundSegment,
                inboundSegment,
                passengerResponses
        );
    }
    
    public void cancelBookingByAdmin(String bookingCode) {
        AirBooking booking = airBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("예약이 없습니다."));

        String status = booking.getBookingStatus();

        if (!"HELD".equals(status) && !"CONFIRMED".equals(status)) {
            throw new IllegalStateException("현재 상태에서는 관리자 취소가 불가능합니다. 현재 상태: " + status);
        }

        airBookingService.cancelBooking(bookingCode);
    }

    private AirBookingAdminListRowResponse toListRow(AirBooking booking) {
        List<AirBookingSegment> segments = airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());

        Flight outboundFlight = null;
        Flight inboundFlight = null;

        for (AirBookingSegment segment : segments) {
            if ("OUTBOUND".equals(segment.getDirection())) {
                outboundFlight = loadFlight(segment.getFlightId());
            } else if ("INBOUND".equals(segment.getDirection())) {
                inboundFlight = loadFlight(segment.getFlightId());
            }
        }

        String depAirportCode = outboundFlight != null ? outboundFlight.getDepAirportCode() : "-";
        String arrAirportCode = outboundFlight != null ? outboundFlight.getArrAirportCode() : "-";
        LocalDateTime departTime = outboundFlight != null ? outboundFlight.getDeptime() : null;
        LocalDateTime returnTime = inboundFlight != null ? inboundFlight.getDeptime() : null;

        return new AirBookingAdminListRowResponse(
                booking.getBookingCode(),
                booking.getMemberId(),
                booking.getTripType(),
                booking.getBookingStatus(),
                depAirportCode,
                arrAirportCode,
                departTime,
                returnTime,
                booking.getAdultCount(),
                booking.getChildCount(),
                booking.getInfantCount(),
                booking.getTotalPrice(),
                booking.getHoldExpiresAt(),
                booking.getCreatedAt()
        );
    }

    private Flight loadFlight(Long flightId) {
        return flightRepository.findById(flightId).orElse(null);
    }

    private AirBookingSegmentResponse buildSegmentResponse(AirBookingSegment segment) {
        Flight flight = flightRepository.findById(segment.getFlightId())
                .orElseThrow(() -> new IllegalArgumentException("예약된 항공편을 찾을 수 없습니다."));

        int durationMinutes = calculateDurationMinutes(flight);

        return new AirBookingSegmentResponse(
                segment.getDirection(),
                flight.getAirline(),
                flight.getFlightNo(),
                flight.getDepAirportCode(),
                flight.getArrAirportCode(),
                flight.getDeptime(),
                flight.getArrTime(),
                durationMinutes,
                segment.getTotalPrice()
        );
    }

    private int calculateDurationMinutes(Flight flight) {
        if (flight.getDeptime() == null || flight.getArrTime() == null) {
            return 0;
        }

        long minutes = Duration.between(flight.getDeptime(), flight.getArrTime()).toMinutes();
        if (minutes <= 0) {
            return 0;
        }

        return (int) minutes;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private LocalDateTime parseStartDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value).atStartOfDay();
    }

    private LocalDateTime parseEndDateExclusive(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value).plusDays(1).atStartOfDay();
    }
}