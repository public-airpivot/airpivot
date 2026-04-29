package com.adderwave.airpivot.api.ktx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.adderwave.airpivot.api.ktx.entity.KtxBooking;

public interface KtxBookingRepository extends JpaRepository<KtxBooking, Long> {
	
	// 예약번호 조회
	Optional<KtxBooking> findByBresno(String bresno);
	
	// 좌석 예약
	List<KtxBooking> findByBtrainnoAndBgodate(String btrainno, String bgodate);
	
	// 예약 조회
	List<KtxBooking> findByBidOrderByBgodateDesc(String bid);
	
	// 비회원 예약 번호 조회
	List<KtxBooking> findByBnameAndBtelAndBemailOrderByBgodateDesc(String bname, String btel, String bemail);
	
	// 비회원 예약 내역 조회
	Optional<KtxBooking> findByBresnoAndBtel(String bresno, String btel);
	
	// 예약 취소
	void deleteByBresno(String bresno);
}
