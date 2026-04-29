package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.ProductDisplay;
import com.adderwave.airpivot.user.mapper.ProductDisplayMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductDisplayService {

    private final ProductDisplayMapper mapper;

    public List<ProductDisplay> getList(String displayType, Long categoryId) {
        return mapper.findByType(displayType, categoryId);
    }

    public List<ProductDisplay> getListForUser(String displayType, Long categoryId) {
        return mapper.findByTypeForUser(displayType, categoryId);
    }

    @Transactional
    public void add(String displayType, Long categoryId, Long productId) {
        if (mapper.countByTypeAndProduct(displayType, categoryId, productId) > 0) return;
        int nextOrder = mapper.maxOrder(displayType, categoryId) + 1;
        ProductDisplay d = new ProductDisplay();
        d.setDisplayType(displayType);
        d.setCategoryId(categoryId);
        d.setProductId(productId);
        d.setDisplayOrder(nextOrder);
        mapper.insert(d);
    }

    public void remove(String displayType, Long categoryId, Long productId) {
        mapper.deleteByTypeAndProduct(displayType, categoryId, productId);
    }

    @Transactional
    public void reorder(List<Long> displayIds) {
        for (int i = 0; i < displayIds.size(); i++) {
            mapper.updateOrder(displayIds.get(i), i + 1);
        }
    }
}
