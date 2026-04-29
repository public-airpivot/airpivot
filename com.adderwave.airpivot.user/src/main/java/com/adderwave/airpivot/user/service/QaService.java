package com.adderwave.airpivot.user.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.user.dto.Qa;
import com.adderwave.airpivot.user.mapper.QaMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QaService {
	
	private final QaMapper qm;
	
	// 조회
    public List<Qa> qaList(Map<String, Object> map){
        return qm.qaList(map);
    }
    
    // 삭제
    public void qaDelete(int qidx) {
        qm.qaDelete(qidx);
    }
    
    // 상세 조회
    public Qa qaDetail(Integer qidx) {
        return qm.qaDetail(qidx);
    }
    
    // 답변 작성
    public void qaUpdate(Qa qdto) {
        qm.qaUpdate(qdto); 
    }
    
    // 질문 등록
    public void qaInsert(Qa qdto) {
    	qm.qaInsert(qdto);
    }
}