package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelTerminal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelTerminalRepository extends JpaRepository<HotelTerminal, Long> {

    List<HotelTerminal> findByHotelCode(Integer hotelCode);

    @Modifying
    void deleteByHotelCode(Integer hotelCode);
}
