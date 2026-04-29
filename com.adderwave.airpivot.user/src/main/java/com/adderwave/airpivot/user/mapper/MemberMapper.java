package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MemberMapper {
    List<Member> findByStatus(@Param("status") String status);
    List<Member> searchAll(@Param("status") String status, @Param("keyword") String keyword);
    List<Member> searchById(@Param("status") String status, @Param("keyword") String keyword);
    List<Member> searchByName(@Param("status") String status, @Param("keyword") String keyword);
    List<Member> searchByPhone(@Param("status") String status, @Param("keyword") String keyword);
    List<Member> searchByEmail(@Param("status") String status, @Param("keyword") String keyword);
    Member findById(@Param("id") String id);
    void insert(Member member);
    void updateRemarks(@Param("id") String id, @Param("remarks") String remarks);
    void deleteById(@Param("id") String id);
    long count();
    long countByStatus(@Param("status") String status);
    boolean existsById(@Param("id") String id);
}
