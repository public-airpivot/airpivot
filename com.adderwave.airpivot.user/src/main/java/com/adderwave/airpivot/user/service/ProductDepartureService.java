package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.ProductDeparture;
import com.adderwave.airpivot.user.mapper.ProductDepartureMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductDepartureService {
    private final ProductDepartureMapper mapper;

    public List<ProductDeparture> getByProductId(Long productId) {
        return mapper.findByProductId(productId);
    }

    @Transactional
    public void saveDepartures(Long productId, List<Map<String, String>> departures) {
        List<ProductDeparture> existing = mapper.findByProductId(productId);
        Map<String, ProductDeparture> existingMap = existing.stream()
                .filter(e -> e.getDepartureDate() != null)
                .collect(Collectors.toMap(
                        e -> toDepartureKey(e.getDepartureDate(), e.getDepartureTime()),
                        e -> e, (a, b) -> a));

        // 새 목록에 포함된 날짜 키 수집
        var newKeys = departures.stream()
                .map(d -> toDepartureKey(d.get("departureDate"), d.getOrDefault("departureTime", "")))
                .collect(Collectors.toSet());

        // 예약이 있는 출발일은 날짜/시간 변경 또는 삭제 불가
        for (ProductDeparture ex : existing) {
            if (ex.getDepartureDate() == null || !hasReservations(ex)) continue;
            String key = toDepartureKey(ex.getDepartureDate(), ex.getDepartureTime());
            if (!newKeys.contains(key)) {
                throw new IllegalArgumentException("예약이 있는 출발일은 날짜/시간을 변경하거나 삭제할 수 없습니다. (" + key + ")");
            }
        }

        // 새 목록에 없고 예약도 없는 기존 행 삭제
        for (ProductDeparture ex : existing) {
            if (ex.getDepartureDate() == null) continue;
            String key = toDepartureKey(ex.getDepartureDate(), ex.getDepartureTime());
            if (!newKeys.contains(key) && !hasReservations(ex)) {
                mapper.deleteById(ex.getDepartureId());
            }
        }

        for (Map<String, String> d : departures) {
            String dateStr = d.get("departureDate");
            String timeStr = d.getOrDefault("departureTime", null);
            if (timeStr != null && timeStr.isBlank()) timeStr = null;
            String key = toDepartureKey(dateStr, timeStr);

            int min = 10, max = 20;
            String minStr = d.get("minSeats");
            if (minStr != null && !minStr.isBlank()) min = Integer.parseInt(minStr);
            String maxStr = d.get("maxSeats");
            if (maxStr != null && !maxStr.isBlank()) max = Integer.parseInt(maxStr);
            if (min > max) throw new IllegalArgumentException("최소인원이 최대인원보다 클 수 없습니다.");

            ProductDeparture ex = existingMap.get(key);
            if (ex != null) {
                String requestedStatus = d.get("status");
                if (requestedStatus == null || requestedStatus.isBlank()) requestedStatus = ex.getStatus();
                if (hasReservations(ex)) {
                    if (!Objects.equals(min, ex.getMinSeats())) {
                        throw new IllegalArgumentException("예약이 있는 출발일은 최소인원을 변경할 수 없습니다. (" + key + ")");
                    }
                    if (!Objects.equals(requestedStatus, ex.getStatus())) {
                        throw new IllegalArgumentException("예약이 있는 출발일은 상태를 변경할 수 없습니다. (" + key + ")");
                    }
                    if (max < ex.getReservedSeats()) {
                        throw new IllegalArgumentException("예약 인원(" + ex.getReservedSeats() + "명)보다 작은 최대인원을 설정할 수 없습니다.");
                    }
                }
                ex.setDepartureTime(timeStr);
                ex.setStatus(requestedStatus);
                ex.setMinSeats(min);
                ex.setMaxSeats(max);
                mapper.update(ex);
            } else {
                // 새 행 INSERT
                ProductDeparture pd = new ProductDeparture();
                pd.setProductId(productId);
                pd.setDepartureDate(LocalDate.parse(dateStr));
                pd.setDepartureTime(timeStr);
                pd.setStatus(d.getOrDefault("status", "예약가능"));
                pd.setMinSeats(min);
                pd.setMaxSeats(max);
                pd.setReservedSeats(0);
                mapper.insert(pd);
            }
        }
    }

    @Transactional
    public void duplicateDepartures(Long sourceProductId, Long targetProductId) {
        List<ProductDeparture> originals = mapper.findByProductId(sourceProductId);
        for (ProductDeparture orig : originals) {
            ProductDeparture copy = new ProductDeparture();
            copy.setProductId(targetProductId);
            copy.setDepartureDate(orig.getDepartureDate());
            copy.setDepartureTime(orig.getDepartureTime());
            copy.setStatus("예약가능");
            copy.setMinSeats(orig.getMinSeats());
            copy.setMaxSeats(orig.getMaxSeats());
            copy.setReservedSeats(0);
            mapper.insert(copy);
        }
    }

    public void updateStatus(Long departureId, String status) {
        mapper.updateStatus(departureId, status);
    }

    public ProductDeparture getById(Long departureId) {
        return mapper.findById(departureId);
    }

    /**
     * 좌석 예약 — 예약 성공 시 true, 잔여석 부족 시 false.
     * 만석 도달하면 자동으로 STATUS = '매진' 전환.
     */
    @Transactional
    public boolean reserveSeats(Long departureId, int count) {
        return mapper.reserveSeats(departureId, count) > 0;
    }

    /**
     * 좌석 복원 (예약 취소) — 성공 시 true.
     * 매진이었으면 자동으로 STATUS = '예약가능' 복원.
     */
    @Transactional
    public boolean cancelReserveSeats(Long departureId, int count) {
        return mapper.cancelReserveSeats(departureId, count) > 0;
    }

    private boolean hasReservations(ProductDeparture departure) {
        return departure.getReservedSeats() != null && departure.getReservedSeats() > 0;
    }

    private String toDepartureKey(LocalDate date, String time) {
        return toDepartureKey(date != null ? date.toString() : null, time);
    }

    private String toDepartureKey(String date, String time) {
        return (date != null ? date : "") + "|" + (time != null ? time : "");
    }
}
