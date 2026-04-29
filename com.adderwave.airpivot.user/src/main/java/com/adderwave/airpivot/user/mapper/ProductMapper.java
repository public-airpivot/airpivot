package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {
    List<Product> search(@Param("status") String status,
                         @Param("closeReason") String closeReason,
                         @Param("categoryName") String categoryName,
                         @Param("regionName") String regionName,
                         @Param("keyword") String keyword,
                         @Param("departure") String departure,
                         @Param("expiringDays") Integer expiringDays,
                         @Param("includeHidden") boolean includeHidden,
                         @Param("sort") String sort,
                         @Param("hiddenOnly") boolean hiddenOnly,
                         @Param("userVisible") boolean userVisible);
    List<Product> searchForMaster(@Param("deletedOnly") boolean deletedOnly,
                                  @Param("categoryId") Long categoryId,
                                  @Param("keyword") String keyword,
                                  @Param("sort") String sort);
    Product findById(@Param("productId") Long productId);
    Product findByIdForMaster(@Param("productId") Long productId);
    void insert(Product product);
    void update(Product product);
    void deleteById(@Param("productId") Long productId);
    int restoreById(@Param("productId") Long productId);
    int hardDeleteById(@Param("productId") Long productId);
    long count();
    long countByStatus(@Param("status") String status);
    long countHidden();
    long countExpiringByDays(@Param("days") int days);
    void updateStatus(@Param("productId") Long productId, @Param("status") String status);
    void updateStatusWithReason(@Param("productId") Long productId, @Param("status") String status, @Param("closeReason") String closeReason, @Param("closeMemo") String closeMemo);
    void updateVisible(@Param("productId") Long productId, @Param("visible") String visible);
    List<Long> findExpiredProductIds();
    String findProductNameById(@Param("productId") Long productId);
    void correctPreStartProducts();
    void correctFalseExpired();
    void activateReadyProducts();
    void expireOverdueProducts();
    void updateThumbnail(@Param("productId") Long productId, @Param("thumbnail") String thumbnail);
    int isAccommodationCategory(@Param("productId") Long productId);
}
