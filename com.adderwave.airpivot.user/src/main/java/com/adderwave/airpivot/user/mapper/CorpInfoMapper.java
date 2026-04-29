package com.adderwave.airpivot.user.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.adderwave.airpivot.user.dto.CorpInfo;

@Mapper
public interface CorpInfoMapper {
	CorpInfo getCorpInfo();
	void insertCorpInfo(CorpInfo corpInfo); //최초 등록
	void updateCorpInfo(CorpInfo corpInfo); //기존 데이터 수정
}
