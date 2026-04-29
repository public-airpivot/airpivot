package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;
import java.util.Optional;

public interface HotelRoomRepository extends JpaRepository<HotelRoom, Long> {

    List<HotelRoom> findByHotelCode(Integer hotelCode);

    Optional<HotelRoom> findByHotelCodeAndRoomCode(Integer hotelCode, String roomCode);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);
}
