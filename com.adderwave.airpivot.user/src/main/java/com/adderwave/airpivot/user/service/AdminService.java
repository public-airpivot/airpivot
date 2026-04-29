package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.Admin;
import com.adderwave.airpivot.user.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;
    private final PasswordEncoder encoder;

    public List<Admin> findAllAdmins() {
        return adminMapper.findAllAdmins();
    }

    public Admin findById(String aid) {
        return adminMapper.findById(aid);
    }

    public boolean existsById(String aid) {
        return adminMapper.findById(aid) != null;
    }

    public void create(Admin admin) {
        admin.setApw(encoder.encode(admin.getApw()));
        admin.setArole("ADMIN");
        adminMapper.insert(admin);
    }

    public void update(Admin admin) {
        adminMapper.update(admin);
    }

    public void delete(String aid) {
        adminMapper.delete(aid);
    }
}
