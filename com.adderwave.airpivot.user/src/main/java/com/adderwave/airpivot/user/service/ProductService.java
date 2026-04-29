package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.Product;
import com.adderwave.airpivot.user.mapper.ProductDepartureMapper;
import com.adderwave.airpivot.user.mapper.ProductDisplayMapper;
import com.adderwave.airpivot.user.mapper.ProductImageMapper;
import com.adderwave.airpivot.user.mapper.ProductMapper;
import com.adderwave.airpivot.user.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductDepartureService departureService;
    private final ProductDepartureMapper productDepartureMapper;
    private final ProductDisplayMapper productDisplayMapper;
    private final ProductImageMapper productImageMapper;
    private final ReviewMapper reviewMapper;

    public List<Product> getList(String status, String closeReason, String category, String region,
                                  String keyword, String departure, Integer expiringDays,
                                  boolean includeHidden, String sort, String visibleOnly) {
        return productMapper.search(
                (status != null && !status.isBlank()) ? status : null,
                (closeReason != null && !closeReason.isBlank()) ? closeReason : null,
                (category != null && !category.isBlank()) ? category : null,
                (region != null && !region.isBlank()) ? region : null,
                (keyword != null && !keyword.isBlank()) ? keyword : null,
                (departure != null && !departure.isBlank()) ? departure : null,
                expiringDays, includeHidden,
                (sort != null && !sort.isBlank()) ? sort : null,
                "hidden".equals(visibleOnly),
                "user".equals(visibleOnly)
        );
    }

    public Product get(Long id) {
        return productMapper.findById(id);
    }

    public List<Product> getMasterList(boolean deletedOnly, Long categoryId, String keyword, String sort) {
        return productMapper.searchForMaster(
                deletedOnly,
                categoryId,
                (keyword != null && !keyword.isBlank()) ? keyword : null,
                (sort != null && !sort.isBlank()) ? sort : null
        );
    }

    public Long create(Map<String, String> params) {
        Product p = new Product();
        mapParams(p, params);
        if (p.getVisible() == null) p.setVisible("Y");
        adjustStatusByDates(p);
        productMapper.insert(p);
        return p.getProductId();
    }

    private static final Map<String, String> FIELD_LABELS = new LinkedHashMap<>();
    static {
        FIELD_LABELS.put("categoryId", "카테고리");
        FIELD_LABELS.put("status", "판매상태");
        FIELD_LABELS.put("visible", "노출상태");
        FIELD_LABELS.put("name", "상품명");
        FIELD_LABELS.put("subtitle", "한줄소개");
        FIELD_LABELS.put("keywords", "검색어");
        FIELD_LABELS.put("departureConfirmed", "출발확정");
        FIELD_LABELS.put("departureDays", "출발요일");
        FIELD_LABELS.put("saleStartDate", "판매시작일");
        FIELD_LABELS.put("saleEndDate", "판매종료일");
        FIELD_LABELS.put("summary", "주요정보");
        FIELD_LABELS.put("thumbnail", "썸네일");
        FIELD_LABELS.put("description", "상세설명");
    }

    private static String normalize(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static boolean changed(Object a, Object b) {
        return !Objects.equals(normalize(a), normalize(b));
    }

    @Transactional
    public void update(Long id, Map<String, String> params) {
        Product p = productMapper.findById(id);
        if (p == null) throw new IllegalArgumentException("존재하지 않는 상품입니다: " + id);

        Long oldCategoryId = p.getCategoryId();
        String oldStatus = p.getStatus();
        String oldVisible = p.getVisible();
        String oldName = p.getName();
        String oldSubtitle = p.getSubtitle();
        String oldKeywords = p.getKeywords();
        String oldDepartureConfirmed = p.getDepartureConfirmed();
        String oldDepartureDays = p.getDepartureDays();
        LocalDate oldSaleStartDate = p.getSaleStartDate();
        LocalDate oldSaleEndDate = p.getSaleEndDate();
        String oldSummary = p.getSummary();
        String oldThumbnail = p.getThumbnail();
        String oldDescription = p.getDescription();

        mapParams(p, params);
        // 판매기간 변경에 따른 판매상태 자동 전환
        adjustStatusByDates(p);

        List<String> diff = new ArrayList<>();
        if (changed(oldCategoryId, p.getCategoryId())) diff.add("카테고리");
        if (changed(oldStatus, p.getStatus())) diff.add("판매상태");
        if (changed(oldVisible, p.getVisible())) diff.add("노출상태");
        if (changed(oldName, p.getName())) diff.add("상품명");
        if (changed(oldSubtitle, p.getSubtitle())) diff.add("한줄소개");
        if (changed(oldKeywords, p.getKeywords())) diff.add("검색어");
        if (changed(oldDepartureConfirmed, p.getDepartureConfirmed())) diff.add("출발확정");
        if (changed(oldDepartureDays, p.getDepartureDays())) diff.add("출발요일");
        if (changed(oldSaleStartDate, p.getSaleStartDate())) diff.add("판매시작일");
        if (changed(oldSaleEndDate, p.getSaleEndDate())) diff.add("판매종료일");
        if (changed(oldSummary, p.getSummary())) diff.add("주요정보");
        if (changed(oldThumbnail, p.getThumbnail())) diff.add("썸네일");
        if (changed(oldDescription, p.getDescription())) diff.add("상세설명");

        p.setLastModifiedFields(diff.isEmpty() ? null : String.join(",", diff));
        productMapper.update(p);
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    @Transactional
    public boolean restore(Long id) {
        Product product = productMapper.findByIdForMaster(id);
        if (product == null || product.getDeletedAt() == null) {
            return false;
        }
        return productMapper.restoreById(id) > 0;
    }

    @Transactional
    public boolean hardDelete(Long id) {
        Product product = productMapper.findByIdForMaster(id);
        if (product == null || product.getDeletedAt() == null) {
            return false;
        }
        productDisplayMapper.deleteByProductId(id);
        productDepartureMapper.forceDeleteByProductId(id);
        productImageMapper.deleteByProductId(id);
        reviewMapper.deleteByProductId(id);
        return productMapper.hardDeleteById(id) > 0;
    }

    @Transactional
    public String activate(Long id) {
        Product p = productMapper.findById(id);
        if (p == null) return null;
        if (p.getSaleEndDate() != null && p.getSaleEndDate().isBefore(LocalDate.now())) {
            return "ERROR:판매 종료일이 이미 경과했습니다. 판매기간을 먼저 수정해주세요.";
        }
        String newStatus;
        String newVisible;
        if (p.getSaleStartDate() != null && p.getSaleStartDate().isAfter(LocalDate.now())) {
            newStatus = "판매대기";
            newVisible = "N";
        } else {
            newStatus = "판매중";
            newVisible = "Y";
        }
        productMapper.updateStatus(id, newStatus);
        productMapper.updateVisible(id, newVisible);
        return newStatus;
    }

    public void updateStatus(Long id, String status, String closeReason, String closeMemo) {
        if ("판매마감".equals(status) && closeReason != null) {
            productMapper.updateStatusWithReason(id, status, closeReason, closeMemo);
        } else {
            productMapper.updateStatus(id, status);
        }
    }

    public void updateVisible(Long id, String visible) {
        productMapper.updateVisible(id, visible);
    }

    @Transactional
    public void duplicate(Long id) {
        Product original = productMapper.findById(id);
        if (original == null) return;
        Product copy = new Product();
        copy.setCategoryId(original.getCategoryId());
        copy.setRegionId(original.getRegionId());
        copy.setStatus("판매일시중지");
        copy.setVisible("N");
        copy.setCloseReason(null);
        copy.setCloseMemo(null);
        copy.setName(original.getName() + " (복제)");
        copy.setSubtitle(original.getSubtitle());
        copy.setKeywords(original.getKeywords());
        copy.setDepartureConfirmed(original.getDepartureConfirmed());
        copy.setDepartureDays(original.getDepartureDays());
        copy.setSaleStartDate(original.getSaleStartDate());
        copy.setSaleEndDate(original.getSaleEndDate());
        copy.setSummary(original.getSummary());
        copy.setThumbnail(original.getThumbnail());
        copy.setDescription(original.getDescription());
        copy.setOption1Name(original.getOption1Name()); copy.setOption1Desc(original.getOption1Desc());
        copy.setOption1RegularPrice(original.getOption1RegularPrice()); copy.setOption1SalePrice(original.getOption1SalePrice());
        copy.setOption2Name(original.getOption2Name()); copy.setOption2Desc(original.getOption2Desc());
        copy.setOption2RegularPrice(original.getOption2RegularPrice()); copy.setOption2SalePrice(original.getOption2SalePrice());
        copy.setOption3Name(original.getOption3Name()); copy.setOption3Desc(original.getOption3Desc());
        copy.setOption3RegularPrice(original.getOption3RegularPrice()); copy.setOption3SalePrice(original.getOption3SalePrice());
        copy.setOption4Name(original.getOption4Name()); copy.setOption4Desc(original.getOption4Desc());
        copy.setOption4RegularPrice(original.getOption4RegularPrice()); copy.setOption4SalePrice(original.getOption4SalePrice());
        copy.setInclude1(original.getInclude1()); copy.setInclude2(original.getInclude2());
        copy.setInclude3(original.getInclude3()); copy.setInclude4(original.getInclude4()); copy.setInclude5(original.getInclude5());
        copy.setExclude1(original.getExclude1()); copy.setExclude2(original.getExclude2()); copy.setExclude3(original.getExclude3());
        copy.setOptionalInfo(original.getOptionalInfo());
        copy.setGuide1(original.getGuide1()); copy.setGuide2(original.getGuide2());
        copy.setGuide3(original.getGuide3()); copy.setGuide4(original.getGuide4());
        copy.setPdfFile(original.getPdfFile());
        copy.setScheduleUse(original.getScheduleUse()); copy.setScheduleContent(original.getScheduleContent());
        copy.setOptionalTourUse(original.getOptionalTourUse()); copy.setOptionalTourContent(original.getOptionalTourContent());
        copy.setNoteTitle1(original.getNoteTitle1()); copy.setNoteDesc1(original.getNoteDesc1());
        copy.setNoteTitle2(original.getNoteTitle2()); copy.setNoteDesc2(original.getNoteDesc2());
        copy.setNoteTitle3(original.getNoteTitle3()); copy.setNoteDesc3(original.getNoteDesc3());
        productMapper.insert(copy);
        departureService.duplicateDepartures(id, copy.getProductId());
    }

    public Map<String, Long> countByStatus() {
        return Map.of(
                "selling", productMapper.countByStatus("판매중"),
                "waiting", productMapper.countByStatus("판매대기"),
                "stopped", productMapper.countByStatus("판매일시중지"),
                "closed", productMapper.countByStatus("판매마감"),
                "hidden", productMapper.countHidden(),
                "expiring15", productMapper.countExpiringByDays(15),
                "expiring30", productMapper.countExpiringByDays(30),
                "expiring60", productMapper.countExpiringByDays(60),
                "total", productMapper.count()
        );
    }

    private void mapParams(Product p, Map<String, String> params) {
        if (params.containsKey("categoryId") && !params.get("categoryId").isBlank())
            p.setCategoryId(Long.parseLong(params.get("categoryId")));
        if (params.containsKey("regionId") && !params.get("regionId").isBlank())
            p.setRegionId(Long.parseLong(params.get("regionId")));
        if (params.containsKey("status")) p.setStatus(params.get("status"));
        if (params.containsKey("visible")) p.setVisible(params.get("visible"));
        if (params.containsKey("closeReason")) {
            String cr = params.get("closeReason");
            p.setCloseReason((cr != null && !cr.isBlank()) ? cr : null);
        }
        if (params.containsKey("closeMemo")) {
            String cm = params.get("closeMemo");
            p.setCloseMemo((cm != null && !cm.isBlank()) ? cm : null);
        }
        if (!"판매마감".equals(p.getStatus())) {
            p.setCloseReason(null);
            p.setCloseMemo(null);
        }
        if (params.containsKey("name")) {
            String name = blankToNull(params.get("name"));
            if (name == null) throw new IllegalArgumentException("상품명은 필수입니다.");
            p.setName(name);
        }
        if (params.containsKey("subtitle")) p.setSubtitle(blankToNull(params.get("subtitle")));
        if (params.containsKey("keywords")) p.setKeywords(blankToNull(params.get("keywords")));
        if (params.containsKey("departureConfirmed")) p.setDepartureConfirmed(blankToNull(params.get("departureConfirmed")));
        if (params.containsKey("departureDays")) p.setDepartureDays(blankToNull(params.get("departureDays")));
        if (params.containsKey("summary")) p.setSummary(blankToNull(params.get("summary")));
        if (params.containsKey("thumbnail")) p.setThumbnail(blankToNull(params.get("thumbnail")));
        if (params.containsKey("description")) p.setDescription(blankToNull(params.get("description")));
        if (params.containsKey("saleStartDate")) {
            String start = params.get("saleStartDate");
            p.setSaleStartDate(start != null && !start.isBlank() ? LocalDate.parse(start) : null);
        }
        if (params.containsKey("saleEndDate")) {
            String end = params.get("saleEndDate");
            p.setSaleEndDate(end != null && !end.isBlank() ? LocalDate.parse(end) : null);
        }
        // 날짜 검증
        if (p.getSaleStartDate() != null && p.getSaleEndDate() != null && p.getSaleStartDate().isAfter(p.getSaleEndDate())) {
            throw new IllegalArgumentException("판매시작일이 판매종료일보다 늦을 수 없습니다.");
        }
        // 예약옵션
        if (params.containsKey("option1Name")) p.setOption1Name(blankToNull(params.get("option1Name")));
        if (params.containsKey("option1Desc")) p.setOption1Desc(blankToNull(params.get("option1Desc")));
        parseLong(params, "option1RegularPrice", p::setOption1RegularPrice);
        parseLong(params, "option1SalePrice", p::setOption1SalePrice);
        if (params.containsKey("option2Name")) p.setOption2Name(blankToNull(params.get("option2Name")));
        if (params.containsKey("option2Desc")) p.setOption2Desc(blankToNull(params.get("option2Desc")));
        parseLong(params, "option2RegularPrice", p::setOption2RegularPrice);
        parseLong(params, "option2SalePrice", p::setOption2SalePrice);
        if (params.containsKey("option3Name")) p.setOption3Name(blankToNull(params.get("option3Name")));
        if (params.containsKey("option3Desc")) p.setOption3Desc(blankToNull(params.get("option3Desc")));
        parseLong(params, "option3RegularPrice", p::setOption3RegularPrice);
        parseLong(params, "option3SalePrice", p::setOption3SalePrice);
        if (params.containsKey("option4Name")) p.setOption4Name(blankToNull(params.get("option4Name")));
        if (params.containsKey("option4Desc")) p.setOption4Desc(blankToNull(params.get("option4Desc")));
        parseLong(params, "option4RegularPrice", p::setOption4RegularPrice);
        parseLong(params, "option4SalePrice", p::setOption4SalePrice);
        // 포함·불포함
        if (params.containsKey("include1")) p.setInclude1(blankToNull(params.get("include1")));
        if (params.containsKey("include2")) p.setInclude2(blankToNull(params.get("include2")));
        if (params.containsKey("include3")) p.setInclude3(blankToNull(params.get("include3")));
        if (params.containsKey("include4")) p.setInclude4(blankToNull(params.get("include4")));
        if (params.containsKey("include5")) p.setInclude5(blankToNull(params.get("include5")));
        if (params.containsKey("exclude1")) p.setExclude1(blankToNull(params.get("exclude1")));
        if (params.containsKey("exclude2")) p.setExclude2(blankToNull(params.get("exclude2")));
        if (params.containsKey("exclude3")) p.setExclude3(blankToNull(params.get("exclude3")));
        // 선택사항·이용안내
        if (params.containsKey("optionalInfo")) p.setOptionalInfo(blankToNull(params.get("optionalInfo")));
        if (params.containsKey("guide1")) p.setGuide1(blankToNull(params.get("guide1")));
        if (params.containsKey("guide2")) p.setGuide2(blankToNull(params.get("guide2")));
        if (params.containsKey("guide3")) p.setGuide3(blankToNull(params.get("guide3")));
        if (params.containsKey("guide4")) p.setGuide4(blankToNull(params.get("guide4")));
        if (params.containsKey("pdfFile")) p.setPdfFile(blankToNull(params.get("pdfFile")));
        // 일정표·선택관광
        if (params.containsKey("scheduleUse")) p.setScheduleUse(blankToNull(params.get("scheduleUse")));
        if (params.containsKey("scheduleContent")) p.setScheduleContent(blankToNull(params.get("scheduleContent")));
        if (params.containsKey("optionalTourUse")) p.setOptionalTourUse(blankToNull(params.get("optionalTourUse")));
        if (params.containsKey("optionalTourContent")) p.setOptionalTourContent(blankToNull(params.get("optionalTourContent")));
        // 참고사항
        if (params.containsKey("noteTitle1")) p.setNoteTitle1(blankToNull(params.get("noteTitle1")));
        if (params.containsKey("noteDesc1")) p.setNoteDesc1(blankToNull(params.get("noteDesc1")));
        if (params.containsKey("noteTitle2")) p.setNoteTitle2(blankToNull(params.get("noteTitle2")));
        if (params.containsKey("noteDesc2")) p.setNoteDesc2(blankToNull(params.get("noteDesc2")));
        if (params.containsKey("noteTitle3")) p.setNoteTitle3(blankToNull(params.get("noteTitle3")));
        if (params.containsKey("noteDesc3")) p.setNoteDesc3(blankToNull(params.get("noteDesc3")));
    }

    private void parseLong(Map<String, String> params, String key, java.util.function.Consumer<Long> setter) {
        if (params.containsKey(key)) {
            String v = params.get(key);
            setter.accept(v != null && !v.isBlank() ? Long.parseLong(v) : null);
        }
    }

    /**
     * 판매기간에 따라 판매상태/노출상태를 자동 조정합니다.
     * - 시작일이 미래 + 판매중/판매대기 → 판매대기 + 숨김
     * - 종료일이 과거 + 판매중/판매대기 → 판매마감(기간만료) + 숨김
     * - 시작일이 오늘 이전 + 판매대기 → 판매중 + 표시
     * - 판매일시중지/판매마감(수동) 상태는 건드리지 않음
     */
    private void adjustStatusByDates(Product p) {
        LocalDate today = LocalDate.now();
        String status = p.getStatus();
        if (status == null) status = "판매중";

        // 판매일시중지 또는 수동 마감(완판/기타)은 관리자 의도이므로 건드리지 않음
        if ("판매일시중지".equals(status)) return;
        if ("판매마감".equals(status) && !"기간만료".equals(p.getCloseReason())) return;

        // 종료일이 과거 → 기간만료 (상태가 전환될 때만 VISIBLE 변경)
        if (p.getSaleEndDate() != null && p.getSaleEndDate().isBefore(today)) {
            boolean alreadyExpired = "판매마감".equals(status) && "기간만료".equals(p.getCloseReason());
            p.setStatus("판매마감");
            p.setCloseReason("기간만료");
            if (!alreadyExpired) p.setVisible("N"); // 새로 기간만료 된 경우만 숨김
            return;
        }

        // 시작일이 미래 → 판매대기 (상태가 전환될 때만 VISIBLE 변경)
        if (p.getSaleStartDate() != null && p.getSaleStartDate().isAfter(today)) {
            boolean alreadyWaiting = "판매대기".equals(status);
            p.setStatus("판매대기");
            if (!alreadyWaiting) p.setVisible("N"); // 새로 판매대기 된 경우만 숨김
            return;
        }

        // 시작일이 오늘 이전(또는 없음) + 종료일이 오늘 이후(또는 없음) → 판매중
        if ("판매대기".equals(status) || "판매중".equals(status)
                || ("판매마감".equals(status) && "기간만료".equals(p.getCloseReason()))) {
            boolean alreadySelling = "판매중".equals(status);
            p.setStatus("판매중");
            if (!alreadySelling) p.setVisible("Y"); // 새로 판매중 된 경우만 표시
            p.setCloseReason(null);
            p.setCloseMemo(null);
        }
    }

    /**
     * 특가 숙소 완판 처리 — 예약 완료 후 호출.
     * 해당 상품이 '특가 숙소'이고 전체 출발일이 매진이면 판매마감(완판) + 숨김.
     * @return true면 완판 처리됨
     */
    @Transactional
    public boolean checkAndMarkSoldOut(Long productId) {
        if (productMapper.isAccommodationCategory(productId) == 0) return false;
        var departures = productDepartureMapper.findByProductId(productId);
        if (departures.isEmpty()) return false;
        boolean allSoldOut = departures.stream()
                .allMatch(d -> "매진".equals(d.getStatus()));
        if (!allSoldOut) return false;
        productMapper.updateStatusWithReason(productId, "판매마감", "완판", null);
        productMapper.updateVisible(productId, "N");
        return true;
    }

    private String blankToNull(String s) {
        return s != null && !s.isBlank() ? s : null;
    }
}
