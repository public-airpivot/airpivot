package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.config.ProductExpirationScheduler;
import com.adderwave.airpivot.user.dto.Product;
import com.adderwave.airpivot.user.dto.ProductDeparture;
import com.adderwave.airpivot.user.dto.ProductImage;
import com.adderwave.airpivot.user.mapper.ProductImageMapper;
import com.adderwave.airpivot.user.mapper.ProductMapper;
import com.adderwave.airpivot.user.service.ProductDepartureService;
import com.adderwave.airpivot.user.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;
    private final ProductDepartureService departureService;
    private final ProductExpirationScheduler scheduler;
    private final ProductImageMapper imageMapper;
    private final ProductMapper productMapper;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "region", required = false) String region,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "closeReason", required = false) String closeReason,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "departure", required = false) String departure,
            @RequestParam(value = "expiringDays", required = false) Integer expiringDays,
            @RequestParam(value = "includeHidden", required = false, defaultValue = "false") boolean includeHidden,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "visibleOnly", required = false) String visibleOnly) {
        return service.getList(status, closeReason, category, region, keyword, departure, expiringDays, includeHidden, sort, visibleOnly)
                .stream().map(this::toMap).toList();
    }

    @GetMapping("/master")
    public List<Map<String, Object>> masterList(
            @RequestParam(value = "deletedOnly", required = false, defaultValue = "false") boolean deletedOnly,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "sort", required = false) String sort) {
        return service.getMasterList(deletedOnly, categoryId, keyword, sort)
                .stream().map(this::toMap).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable("id") Long id) {
        Product p = service.get(id);
        if (p == null) return ResponseEntity.notFound().build();
        Map<String, Object> result = toMap(p);
        try {
            List<Map<String, Object>> deps = departureService.getByProductId(id).stream().map(d -> {
                Map<String, Object> m = new HashMap<>();
                m.put("departure_id", d.getDepartureId());
                m.put("departure_date", d.getDepartureDate() != null ? d.getDepartureDate().toString() : null);
                m.put("departure_time", d.getDepartureTime());
                m.put("status", d.getStatus());
                m.put("min_seats", d.getMinSeats());
                m.put("max_seats", d.getMaxSeats());
                m.put("reserved_seats", d.getReservedSeats());
                m.put("remaining_seats", d.getMaxSeats() != null && d.getReservedSeats() != null ? d.getMaxSeats() - d.getReservedSeats() : null);
                return m;
            }).toList();
            result.put("departures", deps);
        } catch (Exception e) {
            result.put("departures", List.of());
        }
        try {
            List<Map<String, Object>> imgs = imageMapper.findByProductId(id).stream().map(img -> {
                Map<String, Object> m = new HashMap<>();
                m.put("image_id", img.getImageId());
                m.put("image_path", img.getImagePath());
                m.put("sort_order", img.getSortOrder());
                return m;
            }).toList();
            result.put("images", imgs);
        } catch (Exception e) {
            result.put("images", List.of());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody Map<String, String> params) {
        Long productId = service.create(params);
        return ResponseEntity.status(201).body(Map.of("result", "상품 등록 완료", "product_id", String.valueOf(productId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable("id") Long id, @RequestBody Map<String, String> params) {
        service.update(id, params);
        return ResponseEntity.ok(Map.of("result", "상품 수정 완료"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restore")
    public ResponseEntity<Map<String, String>> restore(@PathVariable("id") Long id) {
        boolean restored = service.restore(id);
        if (!restored) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("result", "상품 복구 완료"));
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Map<String, String>> hardDelete(@PathVariable("id") Long id) {
        boolean deleted = service.hardDelete(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("result", "상품 영구 삭제 완료"));
    }

    @GetMapping("/count")
    public Map<String, Long> count() {
        return service.countByStatus();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> updateStatus(
            @PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        service.updateStatus(id, body.get("status"), body.get("closeReason"), body.get("closeMemo"));
        return ResponseEntity.ok(Map.of("result", "판매상태 변경 완료"));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Map<String, String>> activate(@PathVariable("id") Long id) {
        String result = service.activate(id);
        if (result == null) return ResponseEntity.notFound().build();
        if (result.startsWith("ERROR:")) return ResponseEntity.badRequest().body(Map.of("result", result.substring(6)));
        return ResponseEntity.ok(Map.of("result", "판매 활성화 완료", "newStatus", result));
    }

    @PatchMapping("/{id}/visible")
    public ResponseEntity<Map<String, String>> updateVisible(
            @PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        service.updateVisible(id, body.get("visible"));
        return ResponseEntity.ok(Map.of("result", "노출상태 변경 완료"));
    }

    @PostMapping("/{id}/copy")
    public ResponseEntity<Map<String, String>> copy(@PathVariable("id") Long id) {
        service.duplicate(id);
        return ResponseEntity.status(201).body(Map.of("result", "상품 복제 완료"));
    }

    @GetMapping("/expired-display-removed")
    public Map<String, Object> expiredDisplayRemoved() {
        return Map.of("names", scheduler.getExpiredDisplayRemovedNames());
    }

    /** 특가 숙소 완판 처리 — 예약 완료 후 호출. 특가 숙소가 아니면 무시됨. */
    @PostMapping("/{id}/sold-out")
    public ResponseEntity<Map<String, Object>> markSoldOut(@PathVariable("id") Long id) {
        boolean marked = service.checkAndMarkSoldOut(id);
        return ResponseEntity.ok(Map.of("result", marked ? "완판 처리 완료" : "특가 숙소가 아니므로 무시", "soldOut", marked));
    }

    // ===== 상품 이미지 =====

    @GetMapping("/{id}/images")
    public List<Map<String, Object>> getImages(@PathVariable("id") Long id) {
        return imageMapper.findByProductId(id).stream().map(img -> {
            Map<String, Object> m = new HashMap<>();
            m.put("image_id", img.getImageId());
            m.put("image_path", img.getImagePath());
            m.put("sort_order", img.getSortOrder());
            return m;
        }).toList();
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<Map<String, Object>> addImage(
            @PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        int count = imageMapper.countByProductId(id);
        if (count >= 5) {
            return ResponseEntity.badRequest().body(Map.of("error", "이미지는 최대 5장까지 등록 가능합니다."));
        }
        ProductImage img = new ProductImage();
        img.setProductId(id);
        img.setImagePath(body.get("imagePath"));
        img.setSortOrder(count + 1);
        imageMapper.insert(img);
        if (img.getSortOrder() == 1) {
            syncThumbnail(id, img.getImagePath());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("image_id", img.getImageId());
        result.put("image_path", img.getImagePath());
        result.put("sort_order", img.getSortOrder());
        return ResponseEntity.status(201).body(result);
    }

    @DeleteMapping("/{productId}/images/{imageId}")
    public ResponseEntity<Map<String, String>> deleteImage(
            @PathVariable("productId") Long productId, @PathVariable("imageId") Long imageId) {
        imageMapper.deleteById(imageId);
        List<ProductImage> remaining = imageMapper.findByProductId(productId);
        for (int i = 0; i < remaining.size(); i++) {
            imageMapper.updateSortOrder(remaining.get(i).getImageId(), i + 1);
        }
        ProductImage first = imageMapper.findFirstByProductId(productId);
        syncThumbnail(productId, first != null ? first.getImagePath() : null);
        return ResponseEntity.ok(Map.of("result", "이미지 삭제 완료"));
    }

    @PutMapping("/{id}/images/reorder")
    public ResponseEntity<Map<String, String>> reorderImages(
            @PathVariable("id") Long id, @RequestBody List<Long> imageIds) {
        for (int i = 0; i < imageIds.size(); i++) {
            imageMapper.updateSortOrder(imageIds.get(i), i + 1);
        }
        ProductImage first = imageMapper.findFirstByProductId(id);
        syncThumbnail(id, first != null ? first.getImagePath() : null);
        return ResponseEntity.ok(Map.of("result", "순서 변경 완료"));
    }

    private void syncThumbnail(Long productId, String imagePath) {
        productMapper.updateThumbnail(productId, imagePath);
    }

    private Map<String, Object> toMap(Product p) {
        Map<String, Object> map = new HashMap<>();
        map.put("product_id", p.getProductId());
        map.put("category_id", p.getCategoryId());
        map.put("category_name", p.getCategoryName());
        map.put("category_code", p.getCategoryCode());
        map.put("region_id", p.getRegionId());
        map.put("region_name", p.getRegionName());
        map.put("status", p.getStatus());
        map.put("visible", p.getVisible());
        map.put("close_reason", p.getCloseReason());
        map.put("close_memo", p.getCloseMemo());
        map.put("name", p.getName());
        map.put("subtitle", p.getSubtitle());
        map.put("keywords", p.getKeywords());
        map.put("departure_confirmed", p.getDepartureConfirmed());
        map.put("departure_days", p.getDepartureDays());
        map.put("sale_start_date", p.getSaleStartDate());
        map.put("sale_end_date", p.getSaleEndDate());
        map.put("summary", p.getSummary());
        map.put("thumbnail", p.getThumbnail());
        map.put("description", p.getDescription());
        map.put("option1_name", p.getOption1Name()); map.put("option1_desc", p.getOption1Desc());
        map.put("option1_regular_price", p.getOption1RegularPrice()); map.put("option1_sale_price", p.getOption1SalePrice());
        map.put("option2_name", p.getOption2Name()); map.put("option2_desc", p.getOption2Desc());
        map.put("option2_regular_price", p.getOption2RegularPrice()); map.put("option2_sale_price", p.getOption2SalePrice());
        map.put("option3_name", p.getOption3Name()); map.put("option3_desc", p.getOption3Desc());
        map.put("option3_regular_price", p.getOption3RegularPrice()); map.put("option3_sale_price", p.getOption3SalePrice());
        map.put("option4_name", p.getOption4Name()); map.put("option4_desc", p.getOption4Desc());
        map.put("option4_regular_price", p.getOption4RegularPrice()); map.put("option4_sale_price", p.getOption4SalePrice());
        map.put("include1", p.getInclude1()); map.put("include2", p.getInclude2());
        map.put("include3", p.getInclude3()); map.put("include4", p.getInclude4()); map.put("include5", p.getInclude5());
        map.put("exclude1", p.getExclude1()); map.put("exclude2", p.getExclude2()); map.put("exclude3", p.getExclude3());
        map.put("optional_info", p.getOptionalInfo());
        map.put("guide1", p.getGuide1()); map.put("guide2", p.getGuide2());
        map.put("guide3", p.getGuide3()); map.put("guide4", p.getGuide4());
        map.put("pdf_file", p.getPdfFile());
        map.put("schedule_use", p.getScheduleUse()); map.put("schedule_content", p.getScheduleContent());
        map.put("optional_tour_use", p.getOptionalTourUse()); map.put("optional_tour_content", p.getOptionalTourContent());
        map.put("note_title1", p.getNoteTitle1()); map.put("note_desc1", p.getNoteDesc1());
        map.put("note_title2", p.getNoteTitle2()); map.put("note_desc2", p.getNoteDesc2());
        map.put("note_title3", p.getNoteTitle3()); map.put("note_desc3", p.getNoteDesc3());
        map.put("created_at", formatDateTime(p.getCreatedAt()));
        map.put("updated_at", formatDateTime(p.getUpdatedAt()));
        map.put("deleted_at", formatDateTime(p.getDeletedAt()));
        map.put("last_modified_fields", p.getLastModifiedFields());
        map.put("departure_count", p.getDepartureCount());
        map.put("display_count", p.getDisplayCount());
        map.put("recommended", p.getRecOrder() != null);
        // 카테고리 예약 규칙
        map.put("default_adult_qty", p.getDefaultAdultQty());
        map.put("lock_adult_qty_yn", p.getLockAdultQtyYn());
        map.put("use_child_yn", p.getUseChildYn());
        map.put("use_infant_yn", p.getUseInfantYn());
        map.put("use_disabled_yn", p.getUseDisabledYn());
        map.put("booking_notice", p.getBookingNotice());
        return map;
    }

    private String formatDateTime(LocalDateTime value) {
        return value != null ? value.format(DATE_TIME_FORMATTER) : null;
    }
}
