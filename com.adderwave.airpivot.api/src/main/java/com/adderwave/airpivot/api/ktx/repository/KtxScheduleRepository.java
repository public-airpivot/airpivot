package com.adderwave.airpivot.api.ktx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adderwave.airpivot.api.ktx.entity.KtxSchedule;

public interface KtxScheduleRepository extends JpaRepository<KtxSchedule, Integer> {
    
	// 역 시간표
	@Query("SELECT s FROM KtxSchedule s WHERE s.fidx.fstart = :start AND s.fidx.fend = :end ORDER BY s.sdepartureTime ASC")
    List<KtxSchedule> findByFidx_FstartAndFidx_Fend(@Param("start") String start, @Param("end") String end);
	
	// 요금 검사
	Optional<KtxSchedule> findFirstByStrainnoAndFidx_FstartAndFidx_Fend(String strainno, String fstart, String fend);
}
