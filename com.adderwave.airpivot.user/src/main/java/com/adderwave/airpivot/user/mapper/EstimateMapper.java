package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Estimate;

@Mapper
public interface EstimateMapper {

    // 사용자용 등록
	void insertEstimate(Estimate estimate);

    // 관리자용 목록 조회(페이지네이션)
	List<Estimate> findAllForAdmin(
            @Param("type") String type,
            @Param("keyword") String keyword,
            @Param("offset") int offset,
            @Param("limit") int limit
    );


    // 관리자용 전체 건수 조회
	int countForAdmin(
            @Param("type") String type,
            @Param("keyword") String keyword
    );

    // 관리자용 상세 조회
	 Estimate findByNo(@Param("estimateNo") Long estimateNo);

    // 상태 및 관리자 메모 수정
	 int updateAdminInfo(Estimate estimate);
    
    int deleteEstimate(@Param("estimateNo") Long estimateNo);
}