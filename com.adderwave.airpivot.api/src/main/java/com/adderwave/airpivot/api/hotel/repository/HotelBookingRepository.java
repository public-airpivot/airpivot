package com.adderwave.airpivot.api.hotel.repository;

import com.adderwave.airpivot.api.hotel.entity.HotelBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HotelBookingRepository extends JpaRepository<HotelBooking, Long> {

    List<HotelBooking> findByMemberIdOrderByCreatedAtDesc(String memberId);

    Optional<HotelBooking> findByBookingNo(String bookingNo);

    Optional<HotelBooking> findByBookingNoAndGuestPhone(String bookingNo, String guestPhone);

    boolean existsByBookingNo(String bookingNo);

    List<HotelBooking> findByHotelCodeAndBookingStatus(Integer hotelCode, String status);

    List<HotelBooking> findByGuestNameKoAndGuestPhoneAndGuestEmailOrderByCreatedAtDesc(
            String guestNameKo,
            String guestPhone,
            String guestEmail
    );
}
