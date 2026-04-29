package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.entity.*;
import com.adderwave.airpivot.api.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class HotelBookingService {

    private final HotelBookingRepository bookingRepo;
    private final HotelRoomRepository roomRepo;
    private final HotelInfoRepository hotelInfoRepo;
    private final HotelExchangeRateRepository exchangeRateRepo;
    private final HotelImageRepository imageRepo;
    private final HotelRoomFacilityRepository roomFacilityRepo;
    private final HotelAdminService adminService;
    private final HotelCollectService collectService;

    /**
     * 예약번호 생성 (HTL-00000000, 8자리 랜덤, 중복 방지)
     */
    private String generateBookingNo() {
        String bookingNo;
        do {
            int rand = ThreadLocalRandom.current().nextInt(0, 100_000_000);
            bookingNo = String.format("HTL-%08d", rand);
        } while (bookingRepo.existsByBookingNo(bookingNo));
        return bookingNo;
    }

    /**
     * 예약 생성
     */
    @Transactional
    public Map<String, Object> createBooking(Map<String, Object> request) {
        // 실시간 모드 + 비회원 → 예약 차단
        String memberIdRaw = (String) request.get("memberId");
        if (adminService.isRealtimeMode() && (memberIdRaw == null || memberIdRaw.isBlank())) {
            throw new IllegalArgumentException("실시간 호텔 연동이 활성화되어 있어 비회원 예약이 제한됩니다. 로그인 후 이용해주세요.");
        }

        int hotelCode = Integer.parseInt(request.get("hotelCode").toString());
        String roomCode = (String) request.get("roomCode");
        LocalDate checkIn = LocalDate.parse((String) request.get("checkIn"));
        LocalDate checkOut = LocalDate.parse((String) request.get("checkOut"));
        int adults = Integer.parseInt(request.get("adults").toString());
        int children = request.get("children") != null ? Integer.parseInt(request.get("children").toString()) : 0;
        String guestPhone = normalizePhone((String) request.get("guestPhone"));

        // 객실 잔여 확인 (실시간 모드에서는 Hotelbeds 재고가 우선이므로 DB 체크 스킵)
        HotelRoom room = roomRepo.findByHotelCodeAndRoomCode(hotelCode, roomCode)
                .orElseThrow(() -> new IllegalArgumentException("객실을 찾을 수 없습니다"));

        if (!adminService.isRealtimeMode() && (room.getAvailableRooms() == null || room.getAvailableRooms() <= 0)) {
            throw new IllegalArgumentException("해당 객실의 잔여 수가 없습니다");
        }

        // 가격 계산
        HotelInfo hotel = hotelInfoRepo.findByHotelCode(hotelCode)
                .orElseThrow(() -> new IllegalArgumentException("호텔을 찾을 수 없습니다"));

        BigDecimal exRate = exchangeRateRepo.findByCurrencyFromAndCurrencyTo("EUR", "KRW")
                .map(HotelExchangeRate::getRate).orElse(new BigDecimal("1450.00"));

        BigDecimal profitRate = hotel.getProfitRate() != null ? hotel.getProfitRate() : BigDecimal.ZERO;
        BigDecimal basePrice = room.getBaseNetPrice() != null && room.getBaseNetPrice().compareTo(BigDecimal.ZERO) > 0
                ? room.getBaseNetPrice()
                : (hotel.getCostPrice() != null ? hotel.getCostPrice() : BigDecimal.ZERO);

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) throw new IllegalArgumentException("체크아웃은 체크인 이후여야 합니다");

        BigDecimal multiplier = BigDecimal.ONE.add(profitRate.divide(new BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP));
        BigDecimal nightlyPrice = basePrice.multiply(exRate).multiply(multiplier);
        nightlyPrice = nightlyPrice.divide(new BigDecimal("10"), 0, java.math.RoundingMode.DOWN).multiply(new BigDecimal("10"));
        BigDecimal totalPrice = nightlyPrice.multiply(BigDecimal.valueOf(nights));

        // 예약번호 생성
        String bookingNo = generateBookingNo();

        // 예약 생성
        HotelBooking booking = HotelBooking.builder()
                .bookingNo(bookingNo)
                .memberId((String) request.get("memberId"))
                .guestLastNameEn(request.get("guestLastNameEn") != null ? ((String) request.get("guestLastNameEn")).toUpperCase() : null)
                .guestFirstNameEn(request.get("guestFirstNameEn") != null ? ((String) request.get("guestFirstNameEn")).toUpperCase() : null)
                .guestNameEn(buildGuestNameEn(request))
                .guestNameKo((String) request.get("guestNameKo"))
                .guestPhone(guestPhone)
                .guestEmail((String) request.get("guestEmail"))
                .hotelCode(hotelCode)
                .roomCode(roomCode)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .adults(adults)
                .children(children)
                .totalPrice(totalPrice)
                .appliedRate(exRate)
                .arrivalTime((String) request.get("arrivalTime"))
                .smokingPreference((String) request.get("smokingPreference"))
                .specialRequest((String) request.get("specialRequest"))
                .paymentMethod((String) request.get("paymentMethod"))
                .build();

        // 실시간 모드: Hotelbeds Booking API 추가 호출 (저장 전 응답 반영)
        Map<String, Object> liveResult = null;
        if (adminService.isRealtimeMode() && request.get("rateKey") != null) {
            String rateKey = (String) request.get("rateKey");
            String firstName = request.get("guestFirstNameEn") != null ? ((String) request.get("guestFirstNameEn")).toUpperCase() : "GUEST";
            String lastName = request.get("guestLastNameEn") != null ? ((String) request.get("guestLastNameEn")).toUpperCase() : "GUEST";
            liveResult = collectService.createBookingLive(rateKey, firstName, lastName, bookingNo);
            if (liveResult != null) {
                Object ref = liveResult.get("reference");
                Object status = liveResult.get("status");
                if (ref != null && !String.valueOf(ref).isBlank()) {
                    booking.setHotelbedsRef(String.valueOf(ref));
                }
                if (status != null && !String.valueOf(status).isBlank()) {
                    booking.setHotelbedsStatus(String.valueOf(status));
                }
            }
        }

        bookingRepo.save(booking);

        // 잔여 수 차감 (실시간 모드에서는 Hotelbeds 가 재고 판정하므로 DB 차감 스킵)
        if (!adminService.isRealtimeMode() && room.getAvailableRooms() != null && room.getAvailableRooms() > 0) {
            room.setAvailableRooms(room.getAvailableRooms() - 1);
            roomRepo.save(room);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bookingNo", booking.getBookingNo());
        result.put("totalPrice", totalPrice);
        result.put("nights", nights);
        result.put("nightlyPrice", nightlyPrice);
        result.put("hotelName", hotel.getNameKo() != null ? hotel.getNameKo() : hotel.getNameEn());
        result.put("roomName", room.getRoomName());
        result.put("checkIn", checkIn.toString());
        result.put("checkOut", checkOut.toString());
        result.put("cancelDeadline", booking.getCancelDeadline().toString());
        result.put("detailUrl", "/user/hotel/booking/" + booking.getBookingNo());

        if (liveResult != null) {
            result.put("liveBooking", liveResult);
            if (booking.getHotelbedsRef() != null) {
                result.put("hotelbedsRef", booking.getHotelbedsRef());
                result.put("hotelbedsStatus", booking.getHotelbedsStatus());
            }
        }

        return result;
    }

    private String buildGuestNameEn(Map<String, Object> request) {
        String lastName = request.get("guestLastNameEn") != null ? String.valueOf(request.get("guestLastNameEn")).trim() : "";
        String firstName = request.get("guestFirstNameEn") != null ? String.valueOf(request.get("guestFirstNameEn")).trim() : "";
        String fullName = (lastName + " " + firstName).trim();
        return fullName.isEmpty() ? null : fullName.toUpperCase();
    }

    /**
     * 예약 상세 조회 (bookingNo 기준)
     */
    public Map<String, Object> getBookingDetail(String bookingNo) {
        HotelBooking booking = bookingRepo.findByBookingNo(bookingNo)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다"));

        return buildBookingDetail(booking);
    }

    /**
     * 비회원/통합 예약 조회 (bookingNo + 전화번호)
     */
    public Map<String, Object> lookupBooking(String bookingNo, String guestPhone) {
        if (bookingNo == null || bookingNo.isBlank() || guestPhone == null || guestPhone.isBlank()) {
            throw new IllegalArgumentException("예약번호와 전화번호를 모두 입력해주세요.");
        }

        HotelBooking booking = findByBookingNoAndPhoneWithFallback(bookingNo, guestPhone)
                .orElseThrow(() -> new IllegalArgumentException("예약 정보를 찾을 수 없습니다. 예약번호와 전화번호를 확인해주세요."));

        return buildBookingDetail(booking);
    }

    /**
     * 예약 취소 (bookingNo 기준, 사용자 경로 — 취소 기한 검증)
     */
    @Transactional
    public Map<String, Object> cancelBooking(String bookingNo) {
        return cancelBookingInternal(bookingNo, null, false);
    }

    /**
     * 관리자 예약 취소 (취소사유 저장, 취소기한 검증 생략)
     */
    @Transactional
    public Map<String, Object> cancelBookingByAdmin(String bookingNo, String cancelReason) {
        return cancelBookingInternal(bookingNo, cancelReason, true);
    }

    private Map<String, Object> cancelBookingInternal(String bookingNo, String cancelReason, boolean isAdmin) {
        HotelBooking booking = bookingRepo.findByBookingNo(bookingNo)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다"));

        if ("취소".equals(booking.getBookingStatus())) {
            throw new IllegalArgumentException("이미 취소된 예약입니다");
        }

        // 사용자 경로만 취소 기한 검증
        if (!isAdmin && booking.getCancelDeadline() != null && LocalDate.now().isAfter(booking.getCancelDeadline())) {
            throw new IllegalArgumentException("취소 가능 기한(" + booking.getCancelDeadline() + ")이 지났습니다");
        }

        // 실시간 모드 + Hotelbeds 참조 있을 시 외부 취소 호출
        Map<String, Object> liveCancel = null;
        if (booking.getHotelbedsRef() != null && !booking.getHotelbedsRef().isBlank()) {
            liveCancel = collectService.cancelBookingLive(booking.getHotelbedsRef());
            if (liveCancel != null) {
                Object cancelRef = liveCancel.get("cancellationReference");
                Object status = liveCancel.get("status");
                if (cancelRef != null && !String.valueOf(cancelRef).isBlank()) {
                    booking.setHotelbedsCancelRef(String.valueOf(cancelRef));
                }
                if (status != null && !String.valueOf(status).isBlank()) {
                    booking.setHotelbedsStatus(String.valueOf(status));
                }
            }
        }

        booking.setBookingStatus("취소");
        booking.setCancelledAt(LocalDateTime.now());
        if (cancelReason != null && !cancelReason.isBlank()) {
            booking.setCancelReason(cancelReason);
        } else if (isAdmin) {
            booking.setCancelReason("관리자 직접 취소");
        }
        bookingRepo.save(booking);

        // 잔여 수 복구
        roomRepo.findByHotelCodeAndRoomCode(booking.getHotelCode(), booking.getRoomCode())
                .ifPresent(room -> {
                    room.setAvailableRooms((room.getAvailableRooms() != null ? room.getAvailableRooms() : 0) + 1);
                    roomRepo.save(room);
                });

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bookingNo", bookingNo);
        result.put("status", "취소");
        result.put("message", "예약이 취소되었습니다");
        result.put("cancelledAt", booking.getCancelledAt());
        result.put("cancelReason", booking.getCancelReason());
        if (liveCancel != null) {
            result.put("liveCancel", liveCancel);
            result.put("hotelbedsCancelRef", booking.getHotelbedsCancelRef());
            result.put("hotelbedsStatus", booking.getHotelbedsStatus());
        }
        return result;
    }

    /**
     * 로그인 사용자 예약 목록 조회
     */
    public List<Map<String, Object>> getBookingsByMemberId(String memberId) {
        List<HotelBooking> bookings = bookingRepo.findByMemberIdOrderByCreatedAtDesc(memberId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (HotelBooking b : bookings) {
            result.add(buildBookingDetail(b));
        }
        return result;
    }

    /**
     * 비회원 예약번호 찾기 (이름 + 전화번호 + 이메일 모두 일치)
     */
    public List<Map<String, Object>> findGuestBookings(String guestName, String guestPhone, String guestEmail) {
        if (guestName == null || guestName.isBlank()
                || guestPhone == null || guestPhone.isBlank()
                || guestEmail == null || guestEmail.isBlank()) {
            throw new IllegalArgumentException("이름, 전화번호, 이메일을 모두 입력해주세요.");
        }

        String normalizedPhone = normalizePhone(guestPhone);

        List<HotelBooking> bookings = bookingRepo.findByGuestNameKoAndGuestPhoneAndGuestEmailOrderByCreatedAtDesc(
                guestName,
                normalizedPhone,
                guestEmail
        );

        if (bookings.isEmpty() && normalizedPhone != null && !normalizedPhone.equals(guestPhone)) {
            bookings = bookingRepo.findByGuestNameKoAndGuestPhoneAndGuestEmailOrderByCreatedAtDesc(
                    guestName,
                    guestPhone,
                    guestEmail
            );
        }

        if (bookings.isEmpty()) {
            throw new IllegalArgumentException("일치하는 예약 정보를 찾을 수 없습니다. 입력 정보를 확인해주세요.");
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (HotelBooking b : bookings) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bookingNo", b.getBookingNo());
            result.add(item);
        }
        return result;
    }

    /**
     * 예약 상세 정보 조립 (호텔+객실+이미지+시설 포함)
     */
    private Map<String, Object> buildBookingDetail(HotelBooking booking) {
        Map<String, Object> result = new LinkedHashMap<>();

        // 예약 기본 정보
        result.put("bookingNo", booking.getBookingNo());
        result.put("memberId", booking.getMemberId());
        result.put("guestNameEn", booking.getGuestNameEn());
        result.put("guestLastNameEn", booking.getGuestLastNameEn());
        result.put("guestFirstNameEn", booking.getGuestFirstNameEn());
        result.put("guestNameKo", booking.getGuestNameKo());
        result.put("guestPhone", booking.getGuestPhone());
        result.put("guestEmail", booking.getGuestEmail());
        result.put("hotelCode", booking.getHotelCode());
        result.put("roomCode", booking.getRoomCode());
        result.put("checkIn", booking.getCheckIn());
        result.put("checkOut", booking.getCheckOut());
        result.put("adults", booking.getAdults());
        result.put("children", booking.getChildren());
        result.put("totalPrice", booking.getTotalPrice());
        result.put("appliedRate", booking.getAppliedRate());
        result.put("bookingStatus", booking.getBookingStatus());
        result.put("cancelDeadline", booking.getCancelDeadline());
        result.put("hotelbedsRef", booking.getHotelbedsRef());
        result.put("hotelbedsStatus", booking.getHotelbedsStatus());
        result.put("hotelbedsCancelRef", booking.getHotelbedsCancelRef());
        result.put("cancelReason", booking.getCancelReason());
        result.put("cancelledAt", booking.getCancelledAt());
        result.put("isRealtime", booking.getHotelbedsRef() != null && !booking.getHotelbedsRef().isBlank());
        result.put("isMember", booking.getMemberId() != null && !booking.getMemberId().isBlank());
        result.put("arrivalTime", booking.getArrivalTime());
        result.put("smokingPreference", booking.getSmokingPreference());
        result.put("specialRequest", booking.getSpecialRequest());
        result.put("paymentMethod", booking.getPaymentMethod());
        result.put("createdAt", booking.getCreatedAt());

        // 호텔 정보
        hotelInfoRepo.findByHotelCode(booking.getHotelCode()).ifPresent(hotel -> {
            result.put("hotelName", hotel.getNameKo() != null ? hotel.getNameKo() : hotel.getNameEn());
            result.put("hotelNameEn", hotel.getNameEn());
            result.put("starRating", hotel.getStarRating());
            result.put("address", hotel.getAddress());
            result.put("cityName", hotel.getCity());
            result.put("countryCode", hotel.getCountryCode());
            result.put("hotelPhone", hotel.getPhone());
            result.put("hotelEmail", hotel.getEmail());
            result.put("thumbnail", hotel.getThumbnail());
            result.put("accommodationType", hotel.getAccommodationType());
        });

        // 호텔 대표 이미지 (GEN 타입, 최대 3장)
        List<HotelImage> hotelImages = imageRepo.findByHotelCodeAndImageTypeOrderByVisualOrder(booking.getHotelCode(), "GEN");
        List<String> hotelImagePaths = new ArrayList<>();
        for (int i = 0; i < Math.min(3, hotelImages.size()); i++) {
            if (hotelImages.get(i).getImagePath() != null) hotelImagePaths.add(hotelImages.get(i).getImagePath());
        }
        result.put("hotelImages", hotelImagePaths);

        // 객실 정보
        roomRepo.findByHotelCodeAndRoomCode(booking.getHotelCode(), booking.getRoomCode()).ifPresent(room -> {
            result.put("roomName", room.getRoomName());
            result.put("roomTypeName", room.getRoomTypeName());
            result.put("boardName", room.getBoardName());
            result.put("maxPax", room.getMaxPax());
            result.put("maxAdults", room.getMaxAdults());
            result.put("maxChildren", room.getMaxChildren());
            result.put("roomSize", room.getRoomSize());
        });

        // 객실 이미지 (roomCode 매칭 → roomType 매칭 → GEN fallback, 최대 3장)
        List<HotelImage> roomImages = imageRepo.findByHotelCodeAndImageTypeOrderByVisualOrder(booking.getHotelCode(), booking.getRoomCode());
        if (roomImages.isEmpty()) {
            String roomType = booking.getRoomCode().contains(".") ? booking.getRoomCode().split("\\.")[0] : booking.getRoomCode();
            roomImages = imageRepo.findByHotelCodeAndImageTypeOrderByVisualOrder(booking.getHotelCode(), roomType);
        }
        if (roomImages.isEmpty()) {
            roomImages = imageRepo.findByHotelCodeAndImageTypeOrderByVisualOrder(booking.getHotelCode(), "HAB");
        }
        List<String> roomImagePaths = new ArrayList<>();
        for (int i = 0; i < Math.min(3, roomImages.size()); i++) {
            if (roomImages.get(i).getImagePath() != null) roomImagePaths.add(roomImages.get(i).getImagePath());
        }
        result.put("roomImages", roomImagePaths);

        // 객실 시설 정보
        List<HotelRoomFacility> facilities = roomFacilityRepo.findByHotelCodeAndRoomCode(booking.getHotelCode(), booking.getRoomCode());
        List<Map<String, Object>> facilityList = new ArrayList<>();
        for (HotelRoomFacility f : facilities) {
            if (f.getYesOrNo() != null && f.getYesOrNo()) {
                Map<String, Object> fm = new LinkedHashMap<>();
                fm.put("description", f.getDescription());
                fm.put("isFree", f.getIsFree());
                facilityList.add(fm);
            }
        }
        result.put("roomFacilities", facilityList);

        result.put("detailUrl", "/user/hotel/booking/" + booking.getBookingNo());

        return result;
    }

    private String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }

        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 11) {
            return digits.substring(0, 3) + "-" + digits.substring(3, 7) + "-" + digits.substring(7);
        }
        if (digits.length() == 10) {
            return digits.substring(0, 3) + "-" + digits.substring(3, 6) + "-" + digits.substring(6);
        }
        return phone.trim();
    }

    /**
     * 관리자 — 예약 검색/필터/페이지네이션
     */
    public Map<String, Object> adminSearch(String searchType, String keyword,
                                           String status, String memberType,
                                           LocalDate checkInFrom, LocalDate checkInTo,
                                           int page, int size) {
        if (page < 1) page = 1;
        if (size < 1 || size > 200) size = 10;

        List<HotelBooking> all = bookingRepo.findAll();

        String kw = keyword == null ? "" : keyword.trim();
        String norm = kw.isBlank() ? "" : normalizePhone(kw);
        String memberTypeFilter = memberType == null ? "" : memberType.trim();
        String statusFilter = status == null ? "" : status.trim();

        List<HotelBooking> filtered = all.stream()
                .filter(b -> {
                    if (statusFilter.isBlank()) return true;
                    return statusFilter.equals(b.getBookingStatus());
                })
                .filter(b -> {
                    if (memberTypeFilter.isBlank()) return true;
                    boolean isMember = b.getMemberId() != null && !b.getMemberId().isBlank();
                    if ("member".equals(memberTypeFilter)) return isMember;
                    if ("guest".equals(memberTypeFilter)) return !isMember;
                    return true;
                })
                .filter(b -> {
                    if (checkInFrom != null && b.getCheckIn() != null && b.getCheckIn().isBefore(checkInFrom)) return false;
                    if (checkInTo != null && b.getCheckIn() != null && b.getCheckIn().isAfter(checkInTo)) return false;
                    return true;
                })
                .filter(b -> {
                    if (kw.isBlank()) return true;
                    String t = searchType == null ? "all" : searchType;
                    switch (t) {
                        case "bookingNo":
                            return b.getBookingNo() != null && b.getBookingNo().toLowerCase().contains(kw.toLowerCase());
                        case "memberId":
                            return b.getMemberId() != null && b.getMemberId().toLowerCase().contains(kw.toLowerCase());
                        case "guestName":
                            return (b.getGuestNameKo() != null && b.getGuestNameKo().contains(kw))
                                    || (b.getGuestNameEn() != null && b.getGuestNameEn().toLowerCase().contains(kw.toLowerCase()));
                        case "guestPhone":
                            return b.getGuestPhone() != null && (b.getGuestPhone().contains(kw) || b.getGuestPhone().contains(norm));
                        default:
                            return matchAny(b, kw, norm);
                    }
                })
                .sorted(Comparator.comparing(HotelBooking::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(java.util.stream.Collectors.toList());

        int total = filtered.size();
        int totalPages = total == 0 ? 1 : (int) Math.ceil(total / (double) size);
        int from = Math.min((page - 1) * size, total);
        int to = Math.min(from + size, total);
        List<HotelBooking> pageItems = filtered.subList(from, to);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (HotelBooking b : pageItems) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("bookingNo", b.getBookingNo());
            row.put("hotelCode", b.getHotelCode());
            String hotelName = hotelInfoRepo.findByHotelCode(b.getHotelCode())
                    .map(h -> h.getNameKo() != null ? h.getNameKo() : h.getNameEn())
                    .orElse("");
            row.put("hotelName", hotelName);
            row.put("checkIn", b.getCheckIn());
            row.put("checkOut", b.getCheckOut());
            row.put("guestNameKo", b.getGuestNameKo());
            row.put("guestPhone", b.getGuestPhone());
            row.put("memberId", b.getMemberId());
            row.put("isMember", b.getMemberId() != null && !b.getMemberId().isBlank());
            row.put("isRealtime", b.getHotelbedsRef() != null && !b.getHotelbedsRef().isBlank());
            row.put("hotelbedsRef", b.getHotelbedsRef());
            row.put("totalPrice", b.getTotalPrice());
            row.put("bookingStatus", b.getBookingStatus());
            row.put("createdAt", b.getCreatedAt());
            rows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("totalCount", total);
        result.put("currentPage", page);
        result.put("size", size);
        result.put("totalPages", totalPages);
        return result;
    }

    private boolean matchAny(HotelBooking b, String kw, String norm) {
        String low = kw.toLowerCase();
        if (b.getBookingNo() != null && b.getBookingNo().toLowerCase().contains(low)) return true;
        if (b.getMemberId() != null && b.getMemberId().toLowerCase().contains(low)) return true;
        if (b.getGuestNameKo() != null && b.getGuestNameKo().contains(kw)) return true;
        if (b.getGuestNameEn() != null && b.getGuestNameEn().toLowerCase().contains(low)) return true;
        if (b.getGuestPhone() != null && (b.getGuestPhone().contains(kw) || (norm != null && b.getGuestPhone().contains(norm)))) return true;
        if (b.getGuestEmail() != null && b.getGuestEmail().toLowerCase().contains(low)) return true;
        return false;
    }

    /**
     * 관리자 — 예약 통계 (전체/예약완료/취소 + 실시간/더미)
     */
    public Map<String, Object> adminStats() {
        List<HotelBooking> all = bookingRepo.findAll();
        long total = all.size();
        long confirmed = all.stream().filter(b -> "예약완료".equals(b.getBookingStatus())).count();
        long cancelled = all.stream().filter(b -> "취소".equals(b.getBookingStatus())).count();
        long realtime = all.stream().filter(b -> b.getHotelbedsRef() != null && !b.getHotelbedsRef().isBlank()).count();
        long dummy = total - realtime;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("confirmed", confirmed);
        result.put("cancelled", cancelled);
        result.put("realtime", realtime);
        result.put("dummy", dummy);
        return result;
    }

    /**
     * 관리자 — 예약 상태 변경
     */
    @Transactional
    public Map<String, Object> updateStatusByAdmin(String bookingNo, String newStatus) {
        HotelBooking booking = bookingRepo.findByBookingNo(bookingNo)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다"));
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("변경할 상태를 입력해주세요");
        }
        booking.setBookingStatus(newStatus);
        bookingRepo.save(booking);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bookingNo", bookingNo);
        result.put("bookingStatus", newStatus);
        return result;
    }

    private Optional<HotelBooking> findByBookingNoAndPhoneWithFallback(String bookingNo, String guestPhone) {
        String normalizedPhone = normalizePhone(guestPhone);
        Optional<HotelBooking> booking = bookingRepo.findByBookingNoAndGuestPhone(bookingNo, normalizedPhone);

        if (booking.isEmpty() && normalizedPhone != null && !normalizedPhone.equals(guestPhone)) {
            booking = bookingRepo.findByBookingNoAndGuestPhone(bookingNo, guestPhone);
        }

        return booking;
    }
}
