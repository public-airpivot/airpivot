package com.adderwave.airpivot.user.mapper;

import com.adderwave.airpivot.user.dto.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {
    Admin findById(@Param("aid") String aid);
    List<Admin> findAllAdmins();
    void insert(Admin admin);
    void update(Admin admin);
    void delete(@Param("aid") String aid);
    long count();
    void updatePassword(@Param("aid") String aid, @Param("apw") String apw);
}
