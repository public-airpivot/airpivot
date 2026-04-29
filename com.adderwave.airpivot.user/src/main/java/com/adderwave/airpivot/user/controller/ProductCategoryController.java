package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.ProductCategory;
import com.adderwave.airpivot.user.service.ProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService service;

    @GetMapping
    public List<Map<String, Object>> list() {
        return service.getList().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("category_id", c.getCategoryId());
            map.put("category_code", c.getCategoryCode());
            map.put("category_name", c.getCategoryName());
            map.put("display_order", c.getDisplayOrder());
            map.put("product_count", c.getProductCount());
            map.put("default_adult_qty", c.getDefaultAdultQty());
            map.put("lock_adult_qty_yn", c.getLockAdultQtyYn());
            map.put("use_child_yn", c.getUseChildYn());
            map.put("use_infant_yn", c.getUseInfantYn());
            map.put("use_disabled_yn", c.getUseDisabledYn());
            map.put("booking_notice", c.getBookingNotice());
            return map;
        }).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable("id") Long id) {
        ProductCategory category = service.get(id);
        if (category == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> map = new HashMap<>();
        map.put("category_id", category.getCategoryId());
        map.put("category_code", category.getCategoryCode());
        map.put("category_name", category.getCategoryName());
        map.put("display_order", category.getDisplayOrder());
        map.put("product_count", category.getProductCount() != null ? category.getProductCount() : service.countProducts(id));
        map.put("default_adult_qty", category.getDefaultAdultQty());
        map.put("lock_adult_qty_yn", category.getLockAdultQtyYn());
        map.put("use_child_yn", category.getUseChildYn());
        map.put("use_infant_yn", category.getUseInfantYn());
        map.put("use_disabled_yn", category.getUseDisabledYn());
        map.put("booking_notice", category.getBookingNotice());
        return ResponseEntity.ok(map);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody Map<String, Object> params) {
        ProductCategory c = new ProductCategory();
        c.setCategoryCode((String) params.get("categoryCode"));
        c.setCategoryName((String) params.get("categoryName"));
        c.setDisplayOrder(Integer.parseInt(params.get("displayOrder").toString()));
        c.setDefaultAdultQty(parseInt(params.get("defaultAdultQty"), 1));
        c.setLockAdultQtyYn(parseYn(params.get("lockAdultQtyYn"), "N"));
        c.setUseChildYn(parseYn(params.get("useChildYn"), "Y"));
        c.setUseInfantYn(parseYn(params.get("useInfantYn"), "Y"));
        c.setUseDisabledYn(parseYn(params.get("useDisabledYn"), "N"));
        c.setBookingNotice(blankToNull((String) params.get("bookingNotice")));
        service.create(c);
        return ResponseEntity.status(201).body(Map.of("result", "카테고리 등록 완료"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable("id") Long id, @RequestBody Map<String, Object> params) {
        ProductCategory current = service.get(id);
        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        current.setCategoryCode((String) params.get("categoryCode"));
        current.setCategoryName((String) params.get("categoryName"));
        current.setDisplayOrder(Integer.parseInt(params.get("displayOrder").toString()));
        current.setDefaultAdultQty(parseInt(params.get("defaultAdultQty"), 1));
        current.setLockAdultQtyYn(parseYn(params.get("lockAdultQtyYn"), "N"));
        current.setUseChildYn(parseYn(params.get("useChildYn"), "Y"));
        current.setUseInfantYn(parseYn(params.get("useInfantYn"), "Y"));
        current.setUseDisabledYn(parseYn(params.get("useDisabledYn"), "N"));
        current.setBookingNotice(blankToNull((String) params.get("bookingNotice")));
        service.update(current);
        return ResponseEntity.ok(Map.of("result", "카테고리 수정 완료"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable("id") Long id) {
        ProductCategory current = service.get(id);
        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        if (service.countProducts(id) > 0) {
            return ResponseEntity.status(409).body(Map.of("message", "등록된 상품이 있는 카테고리는 삭제할 수 없습니다."));
        }

        service.delete(id);
        return ResponseEntity.ok(Map.of("result", "카테고리 삭제 완료"));
    }

    @GetMapping("/check-name")
    public Map<String, Boolean> checkName(@RequestParam("name") String name) {
        return Map.of("exists", service.existsByName(name));
    }

    private Integer parseInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(text);
    }

    private String parseYn(Object value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String text = value.toString().trim();
        if ("Y".equalsIgnoreCase(text)) {
            return "Y";
        }
        if ("N".equalsIgnoreCase(text)) {
            return "N";
        }
        return defaultValue;
    }

    private String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
