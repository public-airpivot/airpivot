package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelDisplaySection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HotelDisplaySectionRepository extends JpaRepository<HotelDisplaySection, Long> {

    List<HotelDisplaySection> findByIsVisibleTrueOrderByDisplayOrder();

    List<HotelDisplaySection> findAllByOrderByDisplayOrder();

    List<HotelDisplaySection> findByShowOnMainTrueAndIsVisibleTrueOrderByMainDisplayOrder();
}
