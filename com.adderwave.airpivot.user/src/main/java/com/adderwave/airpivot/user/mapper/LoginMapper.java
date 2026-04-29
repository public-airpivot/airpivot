package com.adderwave.airpivot.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Member;


@Mapper
public interface LoginMapper {
	Member userLogin(String id);
	String findId(@Param("name") String name, @Param("phone") String phone);
	Integer findUser(@Param("id") String id, @Param("name") String name, @Param("phone") String phone);
	void updatePw(@Param("id") String id, @Param("encodedPw") String newPw);
}
