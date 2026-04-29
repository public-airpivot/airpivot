package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelImageRepository extends JpaRepository<HotelImage, Long> {

    List<HotelImage> findByHotelCodeOrderByVisualOrder(Integer hotelCode);

    List<HotelImage> findByHotelCodeAndImageTypeOrderByVisualOrder(Integer hotelCode, String imageType);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);

    long countByHotelCode(Integer hotelCode);

    List<HotelImage> findByImagePathIsNull();
}
