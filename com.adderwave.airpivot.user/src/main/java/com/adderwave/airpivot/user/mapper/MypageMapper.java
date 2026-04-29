package com.adderwave.airpivot.user.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.adderwave.airpivot.user.dto.Member;

@Mapper
public interface MypageMapper {
	Member userSelect(String id);
	Integer userUpdate(Member member);
	Integer userDelete(String id);
}
