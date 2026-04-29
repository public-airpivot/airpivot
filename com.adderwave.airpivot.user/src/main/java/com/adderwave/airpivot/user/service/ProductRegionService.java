package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.ProductRegion;
import com.adderwave.airpivot.user.mapper.ProductRegionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductRegionService {
    private final ProductRegionMapper mapper;

    public List<ProductRegion> getAll() { return mapper.findAll(); }
    public ProductRegion get(Long id) { return mapper.findById(id); }

    @Transactional
    public void create(ProductRegion r) { mapper.insert(r); }

    @Transactional
    public void update(ProductRegion r) {
        List<ProductRegion> orderedRegions = new ArrayList<>(mapper.findAll());
        ProductRegion current = orderedRegions.stream()
                .filter(item -> Objects.equals(item.getRegionId(), r.getRegionId()))
                .findFirst()
                .orElse(null);

        if (current == null) {
            return;
        }

        int targetIndex = Math.max(0, Math.min(r.getDisplayOrder() - 1, orderedRegions.size() - 1));
        orderedRegions.removeIf(item -> Objects.equals(item.getRegionId(), r.getRegionId()));
        orderedRegions.add(targetIndex, r);

        for (int i = 0; i < orderedRegions.size(); i++) {
            ProductRegion item = orderedRegions.get(i);
            int newOrder = i + 1;
            if (Objects.equals(item.getRegionId(), r.getRegionId())) {
                r.setDisplayOrder(newOrder);
                mapper.update(r);
            } else if (item.getDisplayOrder() != newOrder) {
                mapper.updateDisplayOrder(item.getRegionId(), newOrder);
            }
        }
    }

    @Transactional
    public void delete(Long id) {
        mapper.deleteById(id);
        normalizeDisplayOrders();
    }

    public int countProducts(Long id) { return mapper.countProductsByRegion(id); }

    private void normalizeDisplayOrders() {
        List<ProductRegion> regions = new ArrayList<>(mapper.findAll());
        for (int i = 0; i < regions.size(); i++) {
            ProductRegion item = regions.get(i);
            int newOrder = i + 1;
            if (item.getDisplayOrder() != newOrder) {
                mapper.updateDisplayOrder(item.getRegionId(), newOrder);
            }
        }
    }
}
