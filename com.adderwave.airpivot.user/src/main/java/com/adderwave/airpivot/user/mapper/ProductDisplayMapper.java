package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.ProductDisplay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductDisplayMapper {
    List<ProductDisplay> findByType(@Param("displayType") String displayType,
                                     @Param("categoryId") Long categoryId);
    void insert(ProductDisplay display);
    void deleteById(@Param("displayId") Long displayId);
    void deleteByTypeAndProduct(@Param("displayType") String displayType,
                                @Param("categoryId") Long categoryId,
                                @Param("productId") Long productId);
    void deleteByProductId(@Param("productId") Long productId);
    void updateOrder(@Param("displayId") Long displayId, @Param("displayOrder") int displayOrder);
    int countByTypeAndProduct(@Param("displayType") String displayType,
                              @Param("categoryId") Long categoryId,
                              @Param("productId") Long productId);
    int maxOrder(@Param("displayType") String displayType, @Param("categoryId") Long categoryId);
    List<ProductDisplay> findByTypeForUser(@Param("displayType") String displayType,
                                            @Param("categoryId") Long categoryId);
}
