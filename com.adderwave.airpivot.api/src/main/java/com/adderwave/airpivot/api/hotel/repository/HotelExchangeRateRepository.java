package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HotelExchangeRateRepository extends JpaRepository<HotelExchangeRate, Long> {

    Optional<HotelExchangeRate> findByCurrencyFromAndCurrencyTo(String from, String to);
}
