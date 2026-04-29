package com.adderwave.airpivot.user.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.adderwave.airpivot.user.dto.Qa;

@Mapper
public interface QaMapper {
	List<Qa> qaList(Map<String, Object> map);
	void qaDelete(Integer qidx);
	Qa qaDetail(Integer qidx);
	void qaUpdate(Qa qdto);
	void qaInsert(Qa qdto);
}