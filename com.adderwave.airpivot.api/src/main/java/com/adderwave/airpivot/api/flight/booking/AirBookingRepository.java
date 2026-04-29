package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AirBookingRepository extends JpaRepository<AirBooking, Long>{
	
	Optional<AirBooking> findByBookingCode(String bookingCode);
	
	boolean existsByBookingCode(String bookingCode);
	
	Optional<AirBooking> findByBookingCodeAndBookerPhone(String bookingCode, String bookerPhone);

    List<AirBooking> findByBookerNameAndBookerPhoneAndBookerEmailOrderByCreatedAtDesc(
            String bookerName,
            String bookerPhone,
            String bookerEmail
    );
    
    Optional<AirBooking> findByBookingCodeAndMemberId(String bookingCode, String memberId);

    List<AirBooking> findByMemberIdOrderByBookingIdDesc(String memberId);

	@Query("select b.bookingCode from AirBooking b where b.bookingStatus = 'HELD' "
			+ "and b.holdExpiresAt is not null and b.holdExpiresAt <= :now order by b.holdExpiresAt asc")
	List<String> findExpiredHeldBookingCodes(@Param("now") LocalDateTime now, Pageable pageable);

	@Query("""
            select b
            from AirBooking b
            where (:bookingCode is null or b.bookingCode like concat('%', :bookingCode, '%'))
              and (:memberId is null or b.memberId like concat('%', :memberId, '%'))
              and (:bookingStatus is null or b.bookingStatus = :bookingStatus)
              and (:fromDate is null or b.createdAt >= :fromDate)
              and (:toDate is null or b.createdAt < :toDate)
            order by b.bookingId desc
            """)
	List<AirBooking> searchAdminBookings(
			@Param("bookingCode") String bookingCode,
			@Param("memberId") String memberId,
			@Param("bookingStatus") String bookingStatus,
			@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate,
			Pageable pageable);
}
