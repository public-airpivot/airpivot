package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelDisplayItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

public interface HotelDisplayItemRepository extends JpaRepository<HotelDisplayItem, Long> {

    List<HotelDisplayItem> findBySectionIdOrderByDisplayOrder(Long sectionId);

    @Modifying
    void deleteBySectionId(Long sectionId);
}
