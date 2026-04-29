package com.adderwave.airpivot.api.ktx.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.adderwave.airpivot.api.ktx.entity.Ktx;

public interface KtxRepository extends JpaRepository<Ktx, Integer> {

    // 역 조회
    @Query(value = "SELECT DISTINCT fstart FROM ktx_fare ORDER BY fstart ASC", nativeQuery = true)
    List<String> ktxStation();
	
}
