package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.MemberDormant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberDormantMapper {
    List<MemberDormant> findAll();
    List<MemberDormant> searchAll(@Param("keyword") String keyword);
    List<MemberDormant> searchById(@Param("keyword") String keyword);
    List<MemberDormant> searchByName(@Param("keyword") String keyword);
    MemberDormant findById(@Param("id") String id);
    void insert(MemberDormant dormant);
    void deleteById(@Param("id") String id);
    long count();
    boolean existsById(@Param("id") String id);
}
