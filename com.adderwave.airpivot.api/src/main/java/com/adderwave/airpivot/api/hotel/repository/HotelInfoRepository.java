package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface HotelInfoRepository extends JpaRepository<HotelInfo, Long> {

    Optional<HotelInfo> findByHotelCode(Integer hotelCode);

    boolean existsByHotelCode(Integer hotelCode);

    List<HotelInfo> findByCountryCode(String countryCode);

    List<HotelInfo> findByIsActiveTrue();

    Page<HotelInfo> findByCountryCode(String countryCode, Pageable pageable);

    @Query("SELECT DISTINCT h.countryCode FROM HotelInfo h ORDER BY h.countryCode")
    List<String> findDistinctCountryCodes();

    @Query("SELECT DISTINCT h.destinationCode FROM HotelInfo h WHERE h.countryCode = :countryCode ORDER BY h.destinationCode")
    List<String> findDistinctDestinationCodesByCountry(@Param("countryCode") String countryCode);

    @Query("SELECT h FROM HotelInfo h WHERE h.destinationCode = :destCode ORDER BY h.ranking ASC")
    List<HotelInfo> findByDestinationCodeOrderByRanking(@Param("destCode") String destCode);

    @Query("SELECT h FROM HotelInfo h WHERE h.isActive = true AND h.countryCode IN :countryCodes")
    List<HotelInfo> findActiveByCountryCodes(@Param("countryCodes") List<String> countryCodes);

    @Query("SELECT h FROM HotelInfo h WHERE h.isActive = true AND h.salePrice > 0")
    Page<HotelInfo> findActiveHotels(Pageable pageable);

    @Query("SELECT COUNT(h) FROM HotelInfo h WHERE h.countryCode = :code")
    long countByCountryCode(@Param("code") String code);

    @Query("SELECT COUNT(h) FROM HotelInfo h WHERE h.isActive = true")
    long countActive();

    @Query("SELECT h.hotelCode FROM HotelInfo h")
    List<Integer> findAllHotelCodes();
}
