package com.adderwave.airpivot.user.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.dto.Estimate;
import com.adderwave.airpivot.user.mapper.EstimateMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstimateService {

    private final EstimateMapper estimateMapper;

    @Transactional
    public void registerEstimate(Estimate estimate) {
        estimate.setStatus("대기중");
        estimate.setRegDate(LocalDateTime.now());
        estimateMapper.insertEstimate(estimate);
    }

    // 관리자용 목록 조회(페이지네이션)
    @Transactional(readOnly = true)
    public List<Estimate> getAdminList(String type, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        return estimateMapper.findAllForAdmin(type, keyword, offset, size);
    }

    // 관리자용 전체 건수 조회
    @Transactional(readOnly = true)
    public int getAdminCount(String type, String keyword) {
        return estimateMapper.countForAdmin(type, keyword);
    }

    // 관리자용 상세 조회
    @Transactional(readOnly = true)
    public Estimate getDetail(Long estimateNo) {
        return estimateMapper.findByNo(estimateNo);
    }

    // 상태 및 메모 수정
    @Transactional
    public boolean updateAdminStatus(Estimate estimate) {
        return estimateMapper.updateAdminInfo(estimate) > 0;
    }
    
    @Transactional
    public boolean deleteEstimate(Long estimateNo) {
        return estimateMapper.deleteEstimate(estimateNo) > 0;
    }
}