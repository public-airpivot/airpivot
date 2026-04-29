package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import com.adderwave.airpivot.api.hotel.entity.*;
import com.adderwave.airpivot.api.hotel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelDisplayService {

    private final HotelDisplaySectionRepository sectionRepo;
    private final HotelDisplayItemRepository itemRepo;
    private final HotelInfoRepository hotelInfoRepo;
    private final RegionMapping regionMapping;

    // ===== 사용자용 =====

    /**
     * 노출 섹션 + 각 섹션의 호텔 카드 데이터
     */
    public List<Map<String, Object>> getDisplaySections() {
        List<HotelDisplaySection> sections = sectionRepo.findByIsVisibleTrueOrderByDisplayOrder();
        List<Map<String, Object>> result = new ArrayList<>();

        for (HotelDisplaySection section : sections) {
            List<HotelDisplayItem> items = itemRepo.findBySectionIdOrderByDisplayOrder(section.getSectionId());
            List<Map<String, Object>> hotels = new ArrayList<>();

            for (HotelDisplayItem item : items) {
                hotelInfoRepo.findByHotelCode(item.getHotelCode()).ifPresent(h -> {
                    if (Boolean.TRUE.equals(h.getIsActive())) {
                        hotels.add(toCard(h));
                    }
                });
            }

            if (!hotels.isEmpty()) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("sectionId", section.getSectionId());
                s.put("title", section.getTitle());
                s.put("description", section.getDescription());
                s.put("hotels", hotels);
                result.add(s);
            }
        }
        return result;
    }

    /**
     * 메인화면 노출 섹션 (홈페이지관리 설정 기반)
     */
    public List<Map<String, Object>> getMainSections() {
        List<HotelDisplaySection> sections = sectionRepo.findByShowOnMainTrueAndIsVisibleTrueOrderByMainDisplayOrder();
        List<Map<String, Object>> result = new ArrayList<>();

        for (HotelDisplaySection section : sections) {
            List<HotelDisplayItem> items = itemRepo.findBySectionIdOrderByDisplayOrder(section.getSectionId());
            List<Map<String, Object>> hotels = new ArrayList<>();

            for (HotelDisplayItem item : items) {
                hotelInfoRepo.findByHotelCode(item.getHotelCode()).ifPresent(h -> {
                    if (Boolean.TRUE.equals(h.getIsActive())) {
                        hotels.add(toCard(h));
                    }
                });
            }

            if (!hotels.isEmpty()) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("sectionId", section.getSectionId());
                s.put("title", section.getTitle());
                s.put("description", section.getDescription());
                s.put("hotels", hotels);
                result.add(s);
            }
        }
        return result;
    }

    /**
     * 호텔 코드 배열로 카드 데이터 조회 (최근 확인용)
     */
    public List<Map<String, Object>> getHotelsByCode(List<Integer> codes) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Integer code : codes) {
            hotelInfoRepo.findByHotelCode(code).ifPresent(h -> result.add(toCard(h)));
        }
        return result;
    }

    // ===== 관리자용 =====

    public List<HotelDisplaySection> getAllSections() {
        return sectionRepo.findAllByOrderByDisplayOrder();
    }

    @Transactional
    public HotelDisplaySection createSection(String title, String description) {
        int maxOrder = sectionRepo.findAllByOrderByDisplayOrder().stream()
                .mapToInt(s -> s.getDisplayOrder() != null ? s.getDisplayOrder() : 0)
                .max().orElse(0);

        return sectionRepo.save(HotelDisplaySection.builder()
                .title(title)
                .description(description)
                .displayOrder(maxOrder + 1)
                .isVisible(true)
                .build());
    }

    @Transactional
    public HotelDisplaySection updateSection(Long sectionId, Map<String, Object> body) {
        HotelDisplaySection section = sectionRepo.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found"));

        if (body.containsKey("title")) section.setTitle((String) body.get("title"));
        if (body.containsKey("description")) section.setDescription((String) body.get("description"));
        if (body.containsKey("displayOrder")) section.setDisplayOrder(Integer.parseInt(body.get("displayOrder").toString()));
        if (body.containsKey("isVisible")) section.setIsVisible(Boolean.parseBoolean(body.get("isVisible").toString()));

        return sectionRepo.save(section);
    }

    @Transactional
    public void deleteSection(Long sectionId) {
        itemRepo.deleteBySectionId(sectionId);
        sectionRepo.deleteById(sectionId);
    }

    public List<HotelDisplayItem> getSectionItems(Long sectionId) {
        return itemRepo.findBySectionIdOrderByDisplayOrder(sectionId);
    }

    /**
     * 홈페이지 메인 노출 설정 배치 저장.
     * body: [{sectionId, showOnMain, mainDisplayOrder}]
     * 전송된 섹션만 업데이트. 미포함 섹션은 건드리지 않음 (기존 "추천숙소 보기" 설정 보호).
     */
    @Transactional
    public void setMainSections(List<Map<String, Object>> entries) {
        if (entries == null) return;
        for (Map<String, Object> entry : entries) {
            Object idVal = entry.get("sectionId");
            if (idVal == null) continue;
            Long id = Long.parseLong(idVal.toString());
            sectionRepo.findById(id).ifPresent(section -> {
                if (entry.containsKey("showOnMain")) {
                    section.setShowOnMain(Boolean.parseBoolean(entry.get("showOnMain").toString()));
                }
                if (entry.containsKey("mainDisplayOrder") && entry.get("mainDisplayOrder") != null) {
                    section.setMainDisplayOrder(Integer.parseInt(entry.get("mainDisplayOrder").toString()));
                }
                sectionRepo.save(section);
            });
        }
    }

    @Transactional
    public void setSectionItems(Long sectionId, List<Integer> hotelCodes) {
        itemRepo.deleteBySectionId(sectionId);
        List<HotelDisplayItem> items = new ArrayList<>();
        for (int i = 0; i < hotelCodes.size(); i++) {
            items.add(HotelDisplayItem.builder()
                    .sectionId(sectionId)
                    .hotelCode(hotelCodes.get(i))
                    .displayOrder(i + 1)
                    .build());
        }
        itemRepo.saveAll(items);
    }

    private Map<String, Object> toCard(HotelInfo h) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("hotelCode", h.getHotelCode());
        card.put("nameEn", h.getNameEn());
        card.put("nameKo", h.getNameKo());
        card.put("countryCode", h.getCountryCode());
        card.put("countryNameKo", regionMapping.getCountryNameKo(h.getCountryCode()));
        card.put("destinationName", h.getDestinationName());
        card.put("starRating", h.getStarRating());
        card.put("hasBreakfast", h.getHasBreakfast());
        card.put("accommodationTag", h.getAccommodationTag());
        card.put("salePrice", h.getSalePrice());
        card.put("thumbnail", h.getThumbnail());
        card.put("segmentsCsv", h.getSegmentsCsv());
        card.put("ranking", h.getRanking());
        return card;
    }
}
