package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelInterestPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelInterestPointRepository extends JpaRepository<HotelInterestPoint, Long> {

    List<HotelInterestPoint> findByHotelCodeOrderByDistance(Integer hotelCode);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);
}
