package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.entity.HotelDisplayItem;
import com.adderwave.airpivot.api.hotel.entity.HotelDisplaySection;
import com.adderwave.airpivot.api.hotel.service.HotelDisplayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HotelDisplayController {

    private final HotelDisplayService displayService;

    // ===== 사용자용 =====

    @GetMapping("/display/sections")
    public List<Map<String, Object>> getDisplaySections() {
        return displayService.getDisplaySections();
    }

    @GetMapping("/display/main-sections")
    public List<Map<String, Object>> getMainSections() {
        return displayService.getMainSections();
    }

    @PostMapping("/cards")
    public List<Map<String, Object>> getHotelsByCode(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Integer> codes = (List<Integer>) body.get("codes");
        return displayService.getHotelsByCode(codes);
    }

    // ===== 관리자용 =====

    @GetMapping("/admin/display/sections")
    public List<HotelDisplaySection> adminGetSections() {
        return displayService.getAllSections();
    }

    @PostMapping("/admin/display/sections")
    public HotelDisplaySection adminCreateSection(@RequestBody Map<String, Object> body) {
        return displayService.createSection(
                (String) body.get("title"),
                (String) body.get("description")
        );
    }

    @PutMapping("/admin/display/sections/{id}")
    public HotelDisplaySection adminUpdateSection(@PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
        return displayService.updateSection(id, body);
    }

    @DeleteMapping("/admin/display/sections/{id}")
    public Map<String, Object> adminDeleteSection(@PathVariable("id") Long id) {
        displayService.deleteSection(id);
        return Map.of("deleted", id);
    }

    @GetMapping("/admin/display/sections/{id}/items")
    public List<HotelDisplayItem> adminGetItems(@PathVariable("id") Long id) {
        return displayService.getSectionItems(id);
    }

    @PutMapping("/admin/display/sections/{id}/items")
    public Map<String, Object> adminSetItems(@PathVariable("id") Long id, @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Integer> hotelCodes = (List<Integer>) body.get("hotelCodes");
        displayService.setSectionItems(id, hotelCodes);
        return Map.of("sectionId", id, "count", hotelCodes.size());
    }

    @PutMapping("/admin/display/main-sections")
    public Map<String, Object> adminSetMainSections(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> entries = (List<Map<String, Object>>) body.get("entries");
        displayService.setMainSections(entries);
        return Map.of("updated", entries != null ? entries.size() : 0);
    }
}
