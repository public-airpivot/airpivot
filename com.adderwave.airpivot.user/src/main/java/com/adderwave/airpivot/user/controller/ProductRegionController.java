package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.ProductRegion;
import com.adderwave.airpivot.user.service.ProductRegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product-regions")
@RequiredArgsConstructor
public class ProductRegionController {

    private final ProductRegionService service;

    @GetMapping
    public List<Map<String, Object>> list() {
        return service.getAll().stream().map(this::toMap).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable("id") Long id) {
        ProductRegion r = service.get(id);
        return r != null ? ResponseEntity.ok(toMap(r)) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody Map<String, String> body) {
        ProductRegion r = new ProductRegion();
        r.setRegionCode(body.get("regionCode"));
        r.setRegionName(body.get("regionName"));
        r.setDisplayOrder(Integer.parseInt(body.getOrDefault("displayOrder", "1")));
        service.create(r);
        return ResponseEntity.status(201).body(Map.of("result", "지역 등록 완료"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        ProductRegion r = new ProductRegion();
        r.setRegionId(id);
        r.setRegionCode(body.get("regionCode"));
        r.setRegionName(body.get("regionName"));
        r.setDisplayOrder(Integer.parseInt(body.getOrDefault("displayOrder", "1")));
        service.update(r);
        return ResponseEntity.ok(Map.of("result", "지역 수정 완료"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable("id") Long id) {
        if (service.countProducts(id) > 0) {
            return ResponseEntity.status(409).body(Map.of("result", "등록된 상품이 있는 지역은 삭제할 수 없습니다."));
        }
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toMap(ProductRegion r) {
        Map<String, Object> map = new HashMap<>();
        map.put("region_id", r.getRegionId());
        map.put("region_code", r.getRegionCode());
        map.put("region_name", r.getRegionName());
        map.put("display_order", r.getDisplayOrder());
        map.put("product_count", r.getProductCount() != null ? r.getProductCount() : service.countProducts(r.getRegionId()));
        return map;
    }
}
