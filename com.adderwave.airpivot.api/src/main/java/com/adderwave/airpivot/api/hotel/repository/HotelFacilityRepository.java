package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelFacilityRepository extends JpaRepository<HotelFacility, Long> {

    List<HotelFacility> findByHotelCode(Integer hotelCode);

    List<HotelFacility> findByHotelCodeAndFacilityGroup(Integer hotelCode, Integer facilityGroup);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);
}
