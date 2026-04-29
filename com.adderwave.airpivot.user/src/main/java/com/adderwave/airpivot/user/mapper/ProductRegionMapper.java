package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.ProductRegion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductRegionMapper {
    List<ProductRegion> findAll();
    ProductRegion findById(@Param("regionId") Long regionId);
    void insert(ProductRegion region);
    void update(ProductRegion region);
    void updateDisplayOrder(@Param("regionId") Long regionId, @Param("displayOrder") int displayOrder);
    void deleteById(@Param("regionId") Long regionId);
    int countProductsByRegion(@Param("regionId") Long regionId);
}
