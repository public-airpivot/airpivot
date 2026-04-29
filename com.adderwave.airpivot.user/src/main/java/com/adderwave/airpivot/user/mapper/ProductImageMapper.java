package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.ProductImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductImageMapper {
    List<ProductImage> findByProductId(@Param("productId") Long productId);
    ProductImage findById(@Param("imageId") Long imageId);
    void insert(ProductImage image);
    void deleteById(@Param("imageId") Long imageId);
    void deleteByProductId(@Param("productId") Long productId);
    void updateSortOrder(@Param("imageId") Long imageId, @Param("sortOrder") int sortOrder);
    int countByProductId(@Param("productId") Long productId);
    ProductImage findFirstByProductId(@Param("productId") Long productId);
}
