package com.adderwave.airpivot.api.flight.booking;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.flight.inventory.FlightInventory;
import com.adderwave.airpivot.api.flight.inventory.FlightInventoryRepository;
import com.adderwave.airpivot.api.flight.pricing.PricingService;
import com.adderwave.airpivot.api.flight.schedule.Flight;
import com.adderwave.airpivot.api.flight.schedule.FlightRepository;
import com.adderwave.airpivot.api.flight.schedule.FlightResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirBookingService {

    private final FlightRepository flightRepository;
    private final FlightInventoryRepository flightInventoryRepository;

    private final AirBookingRepository airBookingRepository;
    private final AirBookingSegmentRepository airBookingSegmentRepository;
    private final AirBookingPassengerRepository airBookingPassengerRepository;

    private final PricingService pricingService;

    @Transactional
    public AirBookingHoldResponse createHold(AirBookingHoldRequest request) {
        validateHoldRequest(request);

        int seatCount = request.getAdultCount() + request.getChildCount();
        if (seatCount <= 0) {
            throw new IllegalArgumentException("좌석이 필요한 승객이 없습니다.");
        }

        Flight outboundFlight = flightRepository.findById(request.getOutboundFlightId())
                .orElseThrow(() -> new IllegalArgumentException("가는 편 항공편이 없습니다."));

        Flight inboundFlight = null;
        if ("ROUND_TRIP".equals(request.getTripType())) {
            inboundFlight = flightRepository.findById(request.getInboundFlightId())
                    .orElseThrow(() -> new IllegalArgumentException("오는 편 항공편이 없습니다."));
        }

        List<Long> inventoryIds = new ArrayList<>();
        inventoryIds.add(outboundFlight.getId());
        if (inboundFlight != null && !inboundFlight.getId().equals(outboundFlight.getId())) {
            inventoryIds.add(inboundFlight.getId());
        }

        Map<Long, FlightInventory> lockedInventoryMap = lockInventories(inventoryIds);

        FlightInventory outboundInventory = lockedInventoryMap.get(outboundFlight.getId());
        validateInventory(outboundInventory, seatCount);

        FlightInventory inboundInventory = null;
        if (inboundFlight != null) {
            inboundInventory = lockedInventoryMap.get(inboundFlight.getId());
            validateInventory(inboundInventory, seatCount);
        }

        FlightResponseDto outboundPrice = priceSingleFlight(outboundFlight);
        FlightResponseDto inboundPrice = null;
        if (inboundFlight != null) {
            inboundPrice = priceSingleFlight(inboundFlight);
        }

        outboundInventory.setHeldSeats(outboundInventory.getHeldSeats() + seatCount);
        flightInventoryRepository.save(outboundInventory);

        if (inboundInventory != null) {
            inboundInventory.setHeldSeats(inboundInventory.getHeldSeats() + seatCount);
            flightInventoryRepository.save(inboundInventory);
        }

        int totalPrice = segmentTotal(outboundPrice, request)
                + (inboundPrice != null ? segmentTotal(inboundPrice, request) : 0);

        AirBooking booking = new AirBooking();
        booking.setBookingCode(generateBookingCode());
        booking.setMemberId(request.getMemberId());
        booking.setTripType(request.getTripType());
        booking.setBookingStatus("HELD");
        booking.setAdultCount(request.getAdultCount());
        booking.setChildCount(request.getChildCount());
        booking.setInfantCount(request.getInfantCount());
        booking.setTotalPrice(totalPrice);
        booking.setHoldExpiresAt(LocalDateTime.now().plusMinutes(10));
        airBookingRepository.save(booking);

        AirBookingSegment outboundSegment = buildSegment(
                booking.getBookingId(),
                "OUTBOUND",
                outboundFlight.getId(),
                seatCount,
                outboundPrice,
                request
        );
        airBookingSegmentRepository.save(outboundSegment);

        if (inboundFlight != null && inboundPrice != null) {
            AirBookingSegment inboundSegment = buildSegment(
                    booking.getBookingId(),
                    "INBOUND",
                    inboundFlight.getId(),
                    seatCount,
                    inboundPrice,
                    request
            );
            airBookingSegmentRepository.save(inboundSegment);
        }

        return new AirBookingHoldResponse(
                booking.getBookingCode(),
                booking.getBookingStatus(),
                booking.getTotalPrice(),
                booking.getHoldExpiresAt()
        );
    }

    @Transactional(readOnly = true)
    public AirBookingDetailResponse getBookingDetail(String bookingCode) {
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

        return new AirBookingDetailResponse(
                booking.getBookingCode(),
                booking.getTripType(),
                booking.getBookingStatus(),
                booking.getTotalPrice(),
                booking.getAdultCount(),
                booking.getChildCount(),
                booking.getInfantCount(),
                booking.getHoldExpiresAt(),
                booking.getBookerName(),
                booking.getBookerPhone(),
                booking.getBookerEmail(),
                outboundSegment,
                inboundSegment,
                passengerResponses
        );
    }

    @Transactional
    public void saveReserveInfo(String bookingCode, AirBookingReserveInfoRequest request) {
        AirBooking booking = requireBooking(bookingCode);
        ensureHeldAndNotExpired(booking);

        validateReserveInfo(booking, request);

        booking.setBookerName(request.getBookerName());
        booking.setBookerPhone(request.getBookerPhone());
        booking.setBookerEmail(request.getBookerEmail());
        airBookingRepository.save(booking);

        airBookingPassengerRepository.deleteByBookingId(booking.getBookingId());

        for (AirPassengerRequest passengerRequest : request.getPassengers()) {
            AirBookingPassenger passenger = new AirBookingPassenger();
            passenger.setBookingId(booking.getBookingId());
            passenger.setPassengerType(passengerRequest.getPassengerType());
            passenger.setLastName(passengerRequest.getLastName());
            passenger.setFirstName(passengerRequest.getFirstName());
            passenger.setBirthDate(passengerRequest.getBirthDate());
            passenger.setGender(passengerRequest.getGender());
            airBookingPassengerRepository.save(passenger);
        }
    }

    @Transactional
    public void confirmBooking(String bookingCode) {
        AirBooking booking = requireBooking(bookingCode);
        ensureHeldAndNotExpired(booking);

        if (booking.getBookerName() == null || booking.getBookerName().isBlank()) {
            throw new IllegalStateException("예약자 정보가 저장되지 않았습니다.");
        }

        int expectedPassengerCount = booking.getAdultCount() + booking.getChildCount() + booking.getInfantCount();
        List<AirBookingPassenger> passengers = airBookingPassengerRepository.findByBookingIdOrderByPassengerIdAsc(booking.getBookingId());
        if (passengers.size() != expectedPassengerCount) {
            throw new IllegalStateException("탑승객 정보가 모두 입력되지 않았습니다.");
        }

        List<AirBookingSegment> segments = airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());
        Map<Long, FlightInventory> inventoryMap = lockInventories(
                segments.stream().map(AirBookingSegment::getFlightId).distinct().toList()
        );

        for (AirBookingSegment segment : segments) {
            FlightInventory inventory = inventoryMap.get(segment.getFlightId());
            inventory.setHeldSeats(Math.max(0, inventory.getHeldSeats() - segment.getSeatCount()));
            inventory.setReservedSeats(inventory.getReservedSeats() + segment.getSeatCount());
            flightInventoryRepository.save(inventory);
        }

        booking.setBookingStatus("CONFIRMED");
        booking.setHoldExpiresAt(null);
        airBookingRepository.save(booking);
    }

    @Transactional
    public void cancelBooking(String bookingCode) {
        AirBooking booking = requireBooking(bookingCode);
        List<AirBookingSegment> segments = airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());

        if ("HELD".equals(booking.getBookingStatus())) {
            Map<Long, FlightInventory> inventoryMap = lockInventories(
                    segments.stream().map(AirBookingSegment::getFlightId).distinct().toList()
            );

            for (AirBookingSegment segment : segments) {
                FlightInventory inventory = inventoryMap.get(segment.getFlightId());
                inventory.setHeldSeats(Math.max(0, inventory.getHeldSeats() - segment.getSeatCount()));
                flightInventoryRepository.save(inventory);
            }
        } else if ("CONFIRMED".equals(booking.getBookingStatus())) {
            Map<Long, FlightInventory> inventoryMap = lockInventories(
                    segments.stream().map(AirBookingSegment::getFlightId).distinct().toList()
            );

            for (AirBookingSegment segment : segments) {
                FlightInventory inventory = inventoryMap.get(segment.getFlightId());
                inventory.setReservedSeats(Math.max(0, inventory.getReservedSeats() - segment.getSeatCount()));
                flightInventoryRepository.save(inventory);
            }
        }

        booking.setBookingStatus("CANCELLED");
        booking.setHoldExpiresAt(null);
        airBookingRepository.save(booking);
    }

    @Transactional
    public void expireBooking(String bookingCode) {
        AirBooking booking = requireBooking(bookingCode);
        if (!"HELD".equals(booking.getBookingStatus())) {
            return;
        }
        expireHeldBookingInternal(booking);
    }

    private AirBooking requireBooking(String bookingCode) {
        return airBookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("예약이 없습니다."));
    }

    private void validateHoldRequest(AirBookingHoldRequest request) {
        if (request.getMemberId() == null || request.getMemberId().isBlank()) {
            throw new IllegalArgumentException("회원 정보가 없습니다.");
        }
        if (!"ONE_WAY".equals(request.getTripType()) && !"ROUND_TRIP".equals(request.getTripType())) {
            throw new IllegalArgumentException("tripType 값이 올바르지 않습니다.");
        }
        if (request.getOutboundFlightId() == null) {
            throw new IllegalArgumentException("가는 편 항공편이 없습니다.");
        }
        if ("ROUND_TRIP".equals(request.getTripType()) && request.getInboundFlightId() == null) {
            throw new IllegalArgumentException("왕복은 오는 편 항공편이 필요합니다.");
        }
        if (request.getAdultCount() < 1) {
            throw new IllegalArgumentException("성인은 최소 1명 이상이어야 합니다.");
        }
        if (request.getChildCount() < 0 || request.getInfantCount() < 0) {
            throw new IllegalArgumentException("승객 수가 올바르지 않습니다.");
        }
    }

    private void validateReserveInfo(AirBooking booking, AirBookingReserveInfoRequest request) {
        if (request.getBookerName() == null || request.getBookerName().isBlank()) {
            throw new IllegalArgumentException("예약자 이름을 입력해주세요.");
        }
        if (request.getBookerPhone() == null || request.getBookerPhone().isBlank()) {
            throw new IllegalArgumentException("예약자 연락처를 입력해주세요.");
        }
        if (request.getBookerEmail() == null || request.getBookerEmail().isBlank()) {
            throw new IllegalArgumentException("예약자 이메일을 입력해주세요.");
        }
        if (request.getPassengers() == null) {
            throw new IllegalArgumentException("탑승객 정보가 없습니다.");
        }

        int expectedPassengerCount = booking.getAdultCount() + booking.getChildCount() + booking.getInfantCount();
        if (request.getPassengers().size() != expectedPassengerCount) {
            throw new IllegalArgumentException("탑승객 수가 일치하지 않습니다.");
        }

        for (AirPassengerRequest passenger : request.getPassengers()) {
            if (passenger.getPassengerType() == null || passenger.getPassengerType().isBlank()) {
                throw new IllegalArgumentException("탑승객 타입이 비어 있습니다.");
            }
            if (passenger.getLastName() == null || passenger.getLastName().isBlank()) {
                throw new IllegalArgumentException("탑승객 영문 성을 입력해주세요.");
            }
            if (passenger.getFirstName() == null || passenger.getFirstName().isBlank()) {
                throw new IllegalArgumentException("탑승객 영문 이름을 입력해주세요.");
            }
        }
    }

    private void ensureHeldAndNotExpired(AirBooking booking) {
        if (!"HELD".equals(booking.getBookingStatus())) {
            throw new IllegalStateException("현재 예약 상태에서는 처리할 수 없습니다.");
        }

        if (booking.getHoldExpiresAt() != null && booking.getHoldExpiresAt().isBefore(LocalDateTime.now())) {
            expireHeldBookingInternal(booking);
            throw new IllegalStateException("홀드 시간이 만료되었습니다.");
        }
    }

    private void validateInventory(FlightInventory inventory, int seatCount) {
        if (inventory == null) {
            throw new IllegalStateException("항공 재고가 없습니다.");
        }
        if ("Y".equalsIgnoreCase(inventory.getStopSale())) {
            throw new IllegalStateException("판매 중지된 항공편입니다.");
        }
        if (inventory.getAvailableSeats() < seatCount) {
            throw new IllegalStateException("잔여 좌석이 부족합니다.");
        }
    }

    private Map<Long, FlightInventory> lockInventories(List<Long> flightIds) {
        Map<Long, FlightInventory> inventoryMap = new LinkedHashMap<>();

        flightIds.stream()
                .distinct()
                .sorted(Comparator.naturalOrder())
                .forEach(flightId -> {
                    FlightInventory inventory = flightInventoryRepository.findByFlightIdForUpdate(flightId)
                            .orElseThrow(() -> new IllegalStateException("항공 재고가 없습니다. flightId=" + flightId));
                    inventoryMap.put(flightId, inventory);
                });

        return inventoryMap;
    }

    private void expireHeldBookingInternal(AirBooking booking) {
        List<AirBookingSegment> segments = airBookingSegmentRepository.findByBookingIdOrderBySegmentIdAsc(booking.getBookingId());
        Map<Long, FlightInventory> inventoryMap = lockInventories(
                segments.stream().map(AirBookingSegment::getFlightId).distinct().toList()
        );

        for (AirBookingSegment segment : segments) {
            FlightInventory inventory = inventoryMap.get(segment.getFlightId());
            inventory.setHeldSeats(Math.max(0, inventory.getHeldSeats() - segment.getSeatCount()));
            flightInventoryRepository.save(inventory);
        }

        booking.setBookingStatus("EXPIRED");
        booking.setHoldExpiresAt(null);
        airBookingRepository.save(booking);
    }

    private FlightResponseDto priceSingleFlight(Flight flight) {
        List<FlightResponseDto> priced = pricingService.calculateFares(List.of(flight));
        if (priced.isEmpty()) {
            throw new IllegalStateException("가격 계산이 불가능한 항공편입니다.");
        }
        return priced.get(0);
    }

    private int segmentTotal(FlightResponseDto dto, AirBookingHoldRequest request) {
        return dto.getAdultFare() * request.getAdultCount()
                + dto.getChildFare() * request.getChildCount()
                + dto.getInfantFare() * request.getInfantCount();
    }

    private AirBookingSegment buildSegment(
            Long bookingId,
            String direction,
            Long flightId,
            int seatCount,
            FlightResponseDto dto,
            AirBookingHoldRequest request
    ) {
        AirBookingSegment segment = new AirBookingSegment();
        segment.setBookingId(bookingId);
        segment.setDirection(direction);
        segment.setFlightId(flightId);
        segment.setSeatCount(seatCount);
        segment.setAdultPrice(dto.getAdultFare());
        segment.setChildPrice(dto.getChildFare());
        segment.setInfantPrice(dto.getInfantFare());
        segment.setTotalPrice(segmentTotal(dto, request));
        return segment;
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

    private String generateBookingCode() {
    	for (int i = 0; i < 100; i++) {
            int number = java.util.concurrent.ThreadLocalRandom.current()
                    .nextInt(10000000, 100000000);

            String bookingCode = "AIR-" + number;

            if (!airBookingRepository.existsByBookingCode(bookingCode)) {
                return bookingCode;
            }
        }

        throw new IllegalStateException("예약코드 생성에 실패했습니다. 다시 시도해주세요.");
    }
}