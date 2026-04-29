package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelRoomFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelRoomFacilityRepository extends JpaRepository<HotelRoomFacility, Long> {

    List<HotelRoomFacility> findByHotelCodeAndRoomCode(Integer hotelCode, String roomCode);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);
}
