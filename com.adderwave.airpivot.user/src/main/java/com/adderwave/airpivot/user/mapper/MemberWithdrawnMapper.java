package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.MemberWithdrawn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberWithdrawnMapper {
    List<MemberWithdrawn> findAll();
    List<MemberWithdrawn> searchAll(@Param("keyword") String keyword);
    List<MemberWithdrawn> searchById(@Param("keyword") String keyword);
    List<MemberWithdrawn> searchByType(@Param("keyword") String keyword);
    List<MemberWithdrawn> searchByReason(@Param("keyword") String keyword);
    void insert(MemberWithdrawn withdrawn);
    long count();
}
