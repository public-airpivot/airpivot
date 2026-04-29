package com.adderwave.airpivot.user.service;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.user.dto.CorpInfo;
import com.adderwave.airpivot.user.mapper.CorpInfoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorpInfoService {
	private final CorpInfoMapper mapper;
	
	public CorpInfo getCorpInfo() {
        return mapper.getCorpInfo();
    }
	
	// 데이터가 없으면 Insert, 있으면 Update를 수행하고 결과를 반환
    public boolean saveCorpInfo(CorpInfo corpInfo) {
        CorpInfo existingInfo = mapper.getCorpInfo();
        
        if (existingInfo == null) {
            mapper.insertCorpInfo(corpInfo);
            return true; // 새로 생성됨
        } else {
            mapper.updateCorpInfo(corpInfo);
            return false; // 수정됨
        }
    }
}
