package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductCategoryMapper {
    List<ProductCategory> findAll();
    ProductCategory findById(@Param("categoryId") Long categoryId);
    void insert(ProductCategory category);
    void update(ProductCategory category);
    void updateDisplayOrder(@Param("categoryId") Long categoryId, @Param("displayOrder") int displayOrder);
    void deleteById(@Param("categoryId") Long categoryId);
    int countProductsByCategoryId(@Param("categoryId") Long categoryId);
    boolean existsByName(@Param("categoryName") String categoryName);
}
