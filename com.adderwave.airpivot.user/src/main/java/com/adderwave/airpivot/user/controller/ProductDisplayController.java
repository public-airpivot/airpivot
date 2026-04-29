package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.ProductDisplay;
import com.adderwave.airpivot.user.service.ProductDisplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product-displays")
@RequiredArgsConstructor
public class ProductDisplayController {

    private final ProductDisplayService service;

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(value = "type") String type,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "forUser", required = false, defaultValue = "false") boolean forUser) {
        List<ProductDisplay> displays = forUser
                ? service.getListForUser(type, categoryId)
                : service.getList(type, categoryId);
        return displays.stream().map(this::toMap).toList();
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> add(@RequestBody Map<String, Object> body) {
        String type = (String) body.get("type");
        Long categoryId = body.get("categoryId") != null ? Long.parseLong(body.get("categoryId").toString()) : null;
        if (body.get("productId") == null) return ResponseEntity.badRequest().body(Map.of("result", "productId 필수"));
        Long productId = Long.parseLong(body.get("productId").toString());
        service.add(type, categoryId, productId);
        return ResponseEntity.status(201).body(Map.of("result", "추가 완료"));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> remove(@RequestBody Map<String, Object> body) {
        String type = (String) body.get("type");
        Long categoryId = body.get("categoryId") != null ? Long.parseLong(body.get("categoryId").toString()) : null;
        if (body.get("productId") == null) return ResponseEntity.badRequest().body(Map.of("result", "productId 필수"));
        Long productId = Long.parseLong(body.get("productId").toString());
        service.remove(type, categoryId, productId);
        return ResponseEntity.ok(Map.of("result", "삭제 완료"));
    }

    @PutMapping("/reorder")
    public ResponseEntity<Map<String, String>> reorder(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Number> ids = (List<Number>) body.get("displayIds");
        List<Long> displayIds = ids.stream().map(Number::longValue).toList();
        service.reorder(displayIds);
        return ResponseEntity.ok(Map.of("result", "순서 변경 완료"));
    }

    private Map<String, Object> toMap(ProductDisplay d) {
        Map<String, Object> map = new HashMap<>();
        map.put("display_id", d.getDisplayId());
        map.put("display_type", d.getDisplayType());
        map.put("category_id", d.getCategoryId());
        map.put("product_id", d.getProductId());
        map.put("display_order", d.getDisplayOrder());
        map.put("product_name", d.getProductName());
        map.put("product_subtitle", d.getProductSubtitle());
        map.put("product_thumbnail", d.getProductThumbnail());
        map.put("product_status", d.getProductStatus());
        map.put("product_visible", d.getProductVisible());
        map.put("category_name", d.getCategoryName());
        return map;
    }
}
