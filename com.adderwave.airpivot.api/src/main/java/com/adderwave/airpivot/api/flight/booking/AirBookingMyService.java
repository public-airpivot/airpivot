package com.adderwave.airpivot.api.flight.booking;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirBookingMyService {

    private final AirBookingRepository airBookingRepository;
    private final AirBookingSegmentRepository airBookingSegmentRepository;
    private final FlightRepository flightRepository;
    private final AirBookingService airBookingService;

    @Transactional(readOnly = true)
    public List<AirBookingMyListResponse> getMyBookings(String memberId) {
        String normalizedMemberId = normalizeMemberId(memberId);

        return airBookingRepository.findByMemberIdOrderByBookingIdDesc(normalizedMemberId)
                .stream()
                .map(this::toMyListResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AirBookingDetailResponse getMyBookingDetail(String memberId, String bookingCode) {
        getOwnedBookingOrThrow(memberId, bookingCode);
        return airBookingService.getBookingDetail(bookingCode);
    }

    @Transactional
    public void cancelMyBooking(String memberId, String bookingCode) {
        getOwnedBookingOrThrow(memberId, bookingCode);
        airBookingService.cancelBooking(bookingCode);
    }

    private AirBooking getOwnedBookingOrThrow(String memberId, String bookingCode) {
        String normalizedMemberId = normalizeMemberId(memberId);
        String normalizedBookingCode = normalizeBookingCode(bookingCode);

        return airBookingRepository.findByBookingCodeAndMemberId(normalizedBookingCode, normalizedMemberId)
                .orElseThrow(() -> new NoSuchElementException("회원 본인 예약이 없습니다."));
    }

    private AirBookingMyListResponse toMyListResponse(AirBooking booking) {
        List<AirBookingSegment> segments =
                airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());

        AirBookingSegment outboundSegment = findSegment(segments, "OUTBOUND");
        AirBookingSegment inboundSegment = findSegment(segments, "INBOUND");

        Flight outboundFlight = getFlight(outboundSegment);
        Flight inboundFlight = getFlight(inboundSegment);

        String depAirportCode = outboundFlight != null ? outboundFlight.getDepAirportCode() : null;
        String arrAirportCode = outboundFlight != null ? outboundFlight.getArrAirportCode() : null;
        java.time.LocalDateTime departTime = outboundFlight != null ? outboundFlight.getDeptime() : null;
        java.time.LocalDateTime returnTime = inboundFlight != null ? inboundFlight.getDeptime() : null;

        return new AirBookingMyListResponse(
                booking.getBookingCode(),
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

    private AirBookingSegment findSegment(List<AirBookingSegment> segments, String direction) {
        return segments.stream()
                .filter(segment -> direction.equalsIgnoreCase(segment.getDirection()))
                .findFirst()
                .orElse(null);
    }

    private Flight getFlight(AirBookingSegment segment) {
        if (segment == null || segment.getFlightId() == null) {
            return null;
        }
        return flightRepository.findById(segment.getFlightId()).orElse(null);
    }

    private String normalizeMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("회원 아이디가 없습니다.");
        }
        return memberId.trim();
    }

    private String normalizeBookingCode(String bookingCode) {
        if (bookingCode == null || bookingCode.isBlank()) {
            throw new IllegalArgumentException("예약코드가 없습니다.");
        }
        return bookingCode.trim();
    }
}