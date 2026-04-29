package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.ProductDeparture;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductDepartureMapper {
    List<ProductDeparture> findByProductId(@Param("productId") Long productId);
    void insert(ProductDeparture departure);
    void update(ProductDeparture departure);
    void updateStatus(@Param("departureId") Long departureId, @Param("status") String status);
    void deleteById(@Param("departureId") Long departureId);
    void deleteByProductId(@Param("productId") Long productId);
    void forceDeleteByProductId(@Param("productId") Long productId);
    int countReservedByProductId(@Param("productId") Long productId);
    ProductDeparture findById(@Param("departureId") Long departureId);
    int reserveSeats(@Param("departureId") Long departureId, @Param("count") int count);
    int cancelReserveSeats(@Param("departureId") Long departureId, @Param("count") int count);
}
