package com.adderwave.airpivot.user.service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.adderwave.airpivot.user.dto.PackageReservation;
import com.adderwave.airpivot.user.dto.PackageReservationCreateRequest;
import com.adderwave.airpivot.user.dto.PackageReservationTraveler;
import com.adderwave.airpivot.user.dto.PackageTravelerRequest;
import com.adderwave.airpivot.user.mapper.PackageReservationMapper;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class PackageReservationService {
   private final PackageReservationMapper mapper;
   private final StringRedisTemplate redisTemplate;
   @Value("${app.package.hold-minutes:10}")
   private int holdMinutes;
   @Value("${app.package.redis-key-prefix:hold:package-reservation:}")
   private String redisKeyPrefix;
   @Transactional
   public Map<String, Object> createReservationHold(String memberId, PackageReservationCreateRequest request) {
       validateCreateRequest(request);
       int updated = mapper.updateDepartureSeatsForHold(request.getDepartureId(), request.getHeadcount());
       if (updated == 0) {
           throw new IllegalArgumentException("잔여석이 부족하거나 예약할 수 없는 출발일입니다.");
       }
       LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(holdMinutes);
       PackageReservation reservation = new PackageReservation();
       reservation.setReservationCode(generateReservationCode());
       reservation.setProductId(request.getProductId());
       reservation.setDepartureId(request.getDepartureId());
       reservation.setMemberId(memberId);
       reservation.setReserverName(request.getReserverName());
       reservation.setReserverPhone(request.getReserverPhone());
       reservation.setReserverEmail(request.getReserverEmail());
       reservation.setOption1Qty(nvl(request.getOption1Qty()));
       reservation.setOption2Qty(nvl(request.getOption2Qty()));
       reservation.setOption3Qty(nvl(request.getOption3Qty()));
       reservation.setOption4Qty(nvl(request.getOption4Qty()));
       reservation.setHeadcount(request.getHeadcount());
       reservation.setTotalPrice(request.getTotalPrice());
       reservation.setReservationStatus("결제대기");
       reservation.setHoldExpiresAt(holdExpiresAt);
       mapper.insertPackageReservation(reservation);
       List<PackageTravelerRequest> travelers =
               request.getTravelers() == null ? new ArrayList<>() : request.getTravelers();
       int order = 1;
       for (PackageTravelerRequest travelerReq : travelers) {
           PackageReservationTraveler traveler = new PackageReservationTraveler();
           traveler.setReservationId(reservation.getReservationId());
           traveler.setTravelerType(blankToDefault(travelerReq.getTravelerType(), "성인"));
           traveler.setLastNameKo(travelerReq.getLastNameKo());
           traveler.setFirstNameKo(travelerReq.getFirstNameKo());
           traveler.setLastNameEn(travelerReq.getLastNameEn());
           traveler.setFirstNameEn(travelerReq.getFirstNameEn());
           traveler.setBirthDate(travelerReq.getBirthDate());
           traveler.setSortOrder(travelerReq.getSortOrder() == null ? order : travelerReq.getSortOrder());
           mapper.insertPackageReservationTraveler(traveler);
           order++;
       }
       redisTemplate.opsForValue().set(
               buildRedisKey(reservation.getReservationId()),
               "PENDING",
               holdMinutes,
               TimeUnit.MINUTES
       );
       Map<String, Object> result = new LinkedHashMap<>();
       result.put("reservation_id", reservation.getReservationId());
       result.put("reservation_code", reservation.getReservationCode());
       result.put("reservation_status", "결제대기");
       result.put("payment_deadline", holdExpiresAt.toString());
       result.put("message", "예약이 생성되었습니다. 10분 내 결제를 완료해 주세요.");
       return result;
   }
   @Transactional(readOnly = true)
   public Map<String, Object> getReservationDetail(Long reservationId, String memberId, boolean admin) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return null;
       }
       if (!admin && !Objects.equals(reservation.getMemberId(), memberId)) {
           return null;
       }
       Map<String, Object> base = mapper.selectAdminPackageReservationDetail(reservationId);
       List<PackageReservationTraveler> travelers =
               mapper.selectPackageReservationTravelersByReservationId(reservationId);
       List<Map<String, Object>> travelerList = new ArrayList<>();
       for (PackageReservationTraveler t : travelers) {
           Map<String, Object> row = new LinkedHashMap<>();
           row.put("traveler_id", t.getTravelerId());
           row.put("traveler_type", t.getTravelerType());
           row.put("last_name_ko", t.getLastNameKo());
           row.put("first_name_ko", t.getFirstNameKo());
           row.put("last_name_en", t.getLastNameEn());
           row.put("first_name_en", t.getFirstNameEn());
           row.put("birth_date", t.getBirthDate());
           row.put("sort_order", t.getSortOrder());
           travelerList.add(row);
       }
       base.put("travelers", travelerList);
       return base;
   }
   @Transactional
   public boolean confirmPayment(Long reservationId, String memberId, boolean admin) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       System.out.println("confirmPayment reservationId = " + reservationId);
       System.out.println("request memberId = " + memberId);
       System.out.println("reservation = " + reservation);
       if (reservation == null) {
           System.out.println("confirmPayment -> reservation not found");
           return false;
       }
       System.out.println("reservation.memberId = " + reservation.getMemberId());
       System.out.println("reservation.status = " + reservation.getReservationStatus());
       if (!admin && reservation.getMemberId() != null && !reservation.getMemberId().equals(memberId)) {
           System.out.println("confirmPayment -> memberId mismatch");
           return false;
       }
       if (!"결제대기".equals(reservation.getReservationStatus())) {
           System.out.println("confirmPayment -> invalid status");
           throw new IllegalArgumentException("결제대기 상태의 예약만 결제할 수 있습니다.");
       }
       mapper.updatePackageReservationToPaid(reservationId);
       redisTemplate.delete(buildRedisKey(reservationId));
       System.out.println("confirmPayment -> success");
       return true;
   }
   @Transactional
   public boolean cancelByUser(Long reservationId, String memberId) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return false;
       }
       if (!Objects.equals(reservation.getMemberId(), memberId)) {
           return false;
       }
       if (!"결제대기".equals(reservation.getReservationStatus())) {
           throw new IllegalArgumentException("결제대기 상태의 예약만 취소할 수 있습니다.");
       }
       mapper.updateDepartureSeatsForRelease(reservation.getDepartureId(), reservation.getHeadcount());
       mapper.updatePackageReservationToUserCanceled(reservationId, "사용자 취소");
       redisTemplate.delete(buildRedisKey(reservationId));
       return true;
   }
   @Transactional
   public void autoCancelByExpiration(Long reservationId) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return;
       }
       if (!"결제대기".equals(reservation.getReservationStatus())) {
           return;
       }
       mapper.updateDepartureSeatsForRelease(reservation.getDepartureId(), reservation.getHeadcount());
       mapper.updatePackageReservationToAutoCanceled(reservationId, "결제시간 초과");
       redisTemplate.delete(buildRedisKey(reservationId));
   }
   @Transactional
   public void recoverExpiredHolds() {
       List<PackageReservation> expired = mapper.selectExpiredPendingPackageReservations();
       for (PackageReservation reservation : expired) {
           autoCancelByExpiration(reservation.getReservationId());
       }
   }
   @Transactional(readOnly = true)
   public Map<String, Object> getAdminReservationPage(int page, int size, String status, String searchType, String searchKeyword) {
       int safePage = Math.max(page, 1);
       int safeSize = size < 1 ? 10 : Math.min(size, 50);
       int offset = (safePage - 1) * safeSize;
       int totalCount = mapper.selectAdminPackageReservationCount(status, searchType, searchKeyword);
       List<Map<String, Object>> list = mapper.selectAdminPackageReservationList(offset, safeSize, status, searchType, searchKeyword);
       int totalPages = totalCount == 0 ? 1 : (int) Math.ceil((double) totalCount / safeSize);
       Map<String, Object> result = new LinkedHashMap<>();
       result.put("list", list);
       result.put("totalCount", totalCount);
       result.put("currentPage", safePage);
       result.put("size", safeSize);
       result.put("totalPages", totalPages);
       result.put("status", blankToDefault(status, ""));
       result.put("searchType", blankToDefault(searchType, "reserverName"));
       result.put("searchKeyword", blankToDefault(searchKeyword, ""));
       return result;
   }
   @Transactional
   public boolean adminUpdateStatus(Long reservationId, String reservationStatus) {
       if (!"결제대기".equals(reservationStatus) && !"결제완료".equals(reservationStatus)) {
           throw new IllegalArgumentException("관리자 상태 변경은 결제대기 또는 결제완료만 가능합니다.");
       }
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return false;
       }
       if (isCanceledStatus(reservation.getReservationStatus())) {
           throw new IllegalArgumentException("취소된 예약은 상태를 변경할 수 없습니다.");
       }
       LocalDateTime holdExpiresAt = null;
       if ("결제대기".equals(reservationStatus)) {
           holdExpiresAt = LocalDateTime.now().plusMinutes(holdMinutes);
       }
       int updated = mapper.updateAdminPackageReservationStatus(reservationId, reservationStatus, holdExpiresAt);
       if (updated == 0) {
           return false;
       }
       if ("결제대기".equals(reservationStatus)) {
           redisTemplate.opsForValue().set(
                   buildRedisKey(reservationId),
                   "PENDING",
                   holdMinutes,
                   TimeUnit.MINUTES
           );
       } else {
           redisTemplate.delete(buildRedisKey(reservationId));
       }
       return true;
   }
   @Transactional
   public boolean adminCancelReservation(Long reservationId, String cancelReason) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return false;
       }
       if (isCanceledStatus(reservation.getReservationStatus())) {
           throw new IllegalArgumentException("이미 취소된 예약입니다.");
       }
       mapper.updateDepartureSeatsForRelease(reservation.getDepartureId(), reservation.getHeadcount());
       mapper.updatePackageReservationToAdminCanceled(reservationId, blankToDefault(cancelReason, "관리자 취소"));
       redisTemplate.delete(buildRedisKey(reservationId));
       return true;
   }
  
   @Transactional(readOnly = true)
   public Map<String, Object> getReservationView(Long reservationId, String memberId, boolean admin) {
       PackageReservation reservation = mapper.selectPackageReservationById(reservationId);
       if (reservation == null) {
           return null;
       }
       if (!admin && reservation.getMemberId() != null && !reservation.getMemberId().equals(memberId)) {
           return null;
       }
       Map<String, Object> view = mapper.selectPackageReservationViewById(reservationId);
       if (view == null) {
           return null;
       }
       List<PackageReservationTraveler> travelers =
               mapper.selectPackageReservationTravelersByReservationId(reservationId);
       List<Map<String, Object>> travelerList = new ArrayList<>();
       for (PackageReservationTraveler t : travelers) {
           Map<String, Object> row = new LinkedHashMap<>();
           row.put("traveler_type", t.getTravelerType());
           row.put("last_name_ko", t.getLastNameKo());
           row.put("first_name_ko", t.getFirstNameKo());
           row.put("last_name_en", t.getLastNameEn());
           row.put("first_name_en", t.getFirstNameEn());
           row.put("birth_date", t.getBirthDate());
           row.put("sort_order", t.getSortOrder());
           travelerList.add(row);
       }
       view.put("travelers", travelerList);
       return view;
   }
  
   private String generateReservationCode() {
       for (int i = 0; i < 30; i++) {
           String code = "PKG-" + ThreadLocalRandom.current().nextInt(10000000, 100000000);
           if (mapper.countByReservationCode(code) == 0) {
               return code;
           }
       }
       throw new IllegalStateException("예약번호 생성에 실패했습니다. 다시 시도해 주세요.");
   }
   private boolean isCanceledStatus(String status) {
       return "사용자취소".equals(status)
               || "자동취소".equals(status)
               || "관리자취소".equals(status);
   }
   private void validateCreateRequest(PackageReservationCreateRequest request) {
       if (request.getProductId() == null) {
           throw new IllegalArgumentException("productId는 필수입니다.");
       }
       if (request.getDepartureId() == null) {
           throw new IllegalArgumentException("departureId는 필수입니다.");
       }
       if (request.getHeadcount() == null || request.getHeadcount() < 1) {
           throw new IllegalArgumentException("headcount는 1 이상이어야 합니다.");
       }
       if (request.getTotalPrice() == null || request.getTotalPrice() < 0) {
           throw new IllegalArgumentException("totalPrice가 올바르지 않습니다.");
       }
       if (request.getReserverName() == null || request.getReserverName().isBlank()) {
           throw new IllegalArgumentException("예약자명은 필수입니다.");
       }
       if (request.getReserverPhone() == null || request.getReserverPhone().isBlank()) {
           throw new IllegalArgumentException("예약자 연락처는 필수입니다.");
       }
       int sum = nvl(request.getOption1Qty())
               + nvl(request.getOption2Qty())
               + nvl(request.getOption3Qty())
               + nvl(request.getOption4Qty());
       if (sum != request.getHeadcount()) {
           throw new IllegalArgumentException("선택 인원수와 headcount가 일치하지 않습니다.");
       }
       if (request.getTravelers() == null || request.getTravelers().size() != request.getHeadcount()) {
           throw new IllegalArgumentException("여행자 수는 headcount와 일치해야 합니다.");
       }
   }
   private int nvl(Integer value) {
       return value == null ? 0 : value;
   }
   private String blankToDefault(String value, String defaultValue) {
       return value == null || value.isBlank() ? defaultValue : value;
   }
   private String buildRedisKey(Long reservationId) {
       return redisKeyPrefix + reservationId;
   }
}
