package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.ProductCategory;
import com.adderwave.airpivot.user.mapper.ProductCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductCategoryService {

    private final ProductCategoryMapper mapper;

    public List<ProductCategory> getList() {
        return mapper.findAll();
    }

    public ProductCategory get(Long id) {
        return mapper.findById(id);
    }

    @Transactional
    public void create(ProductCategory category) {
        mapper.insert(category);
    }

    @Transactional
    public void update(ProductCategory category) {
        List<ProductCategory> orderedCategories = new ArrayList<>(mapper.findAll());
        ProductCategory current = orderedCategories.stream()
                .filter(item -> Objects.equals(item.getCategoryId(), category.getCategoryId()))
                .findFirst()
                .orElse(null);

        if (current == null) {
            return;
        }

        int targetIndex = Math.max(0, Math.min(category.getDisplayOrder() - 1, orderedCategories.size() - 1));
        orderedCategories.removeIf(item -> Objects.equals(item.getCategoryId(), category.getCategoryId()));
        orderedCategories.add(targetIndex, category);

        for (int i = 0; i < orderedCategories.size(); i++) {
            ProductCategory item = orderedCategories.get(i);
            int newOrder = i + 1;
            if (Objects.equals(item.getCategoryId(), category.getCategoryId())) {
                category.setDisplayOrder(newOrder);
                mapper.update(category);
            } else if (item.getDisplayOrder() != newOrder) {
                mapper.updateDisplayOrder(item.getCategoryId(), newOrder);
            }
        }
    }

    @Transactional
    public void delete(Long categoryId) {
        mapper.deleteById(categoryId);
        normalizeDisplayOrders();
    }

    public int countProducts(Long categoryId) {
        return mapper.countProductsByCategoryId(categoryId);
    }

    public boolean existsByName(String name) {
        return mapper.existsByName(name);
    }

    private void normalizeDisplayOrders() {
        List<ProductCategory> categories = new ArrayList<>(mapper.findAll());
        for (int i = 0; i < categories.size(); i++) {
            ProductCategory item = categories.get(i);
            int newOrder = i + 1;
            if (item.getDisplayOrder() != newOrder) {
                mapper.updateDisplayOrder(item.getCategoryId(), newOrder);
            }
        }
    }
}
