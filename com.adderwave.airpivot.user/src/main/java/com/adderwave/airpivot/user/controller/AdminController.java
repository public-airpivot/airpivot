package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.Admin;
import com.adderwave.airpivot.user.mapper.AdminMapper;
import com.adderwave.airpivot.user.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AdminController {

    private final AdminMapper adminMapper;
    private final AdminService adminService;
    private final PasswordEncoder encoder;

    @GetMapping("/admin/test")
    public Map<String, Object> test() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Oracle 연결 성공");
        result.put("adminCount", adminMapper.count());
        return result;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String aid = params.get("username");
        String password = params.get("password");

        Admin admin = adminMapper.findById(aid);

        Map<String, Object> result = new HashMap<>();
        if (admin != null && encoder.matches(password, admin.getApw())) {
            result.put("success", true);
            result.put("username", admin.getAid());
            result.put("name", admin.getAname());
            result.put("email", admin.getAemail());
            result.put("role", admin.getArole());
            result.put("passwordChanged", normalizeYn(admin.getPasswordChanged()));
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            return ResponseEntity.status(401).body(result);
        }
    }

    @GetMapping("/auth/password-status")
    public ResponseEntity<Map<String, Object>> passwordStatus(@RequestParam("username") String aid) {
        Admin admin = adminMapper.findById(aid);
        if (admin == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "username", admin.getAid(),
                "role", admin.getArole(),
                "passwordChanged", normalizeYn(admin.getPasswordChanged())
        ));
    }

    @PutMapping("/auth/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, String> params) {
        String aid = params.get("username");
        String currentPassword = params.get("currentPassword");
        String newPassword = params.get("newPassword");

        Admin admin = adminMapper.findById(aid);

        Map<String, Object> result = new HashMap<>();
        if (admin == null || !encoder.matches(currentPassword, admin.getApw())) {
            result.put("success", false);
            result.put("message", "현재 비밀번호가 올바르지 않습니다.");
            return ResponseEntity.status(401).body(result);
        }

        adminMapper.updatePassword(aid, encoder.encode(newPassword));

        result.put("success", true);
        result.put("message", "비밀번호가 변경되었습니다.");
        return ResponseEntity.ok(result);
    }

    // === 마스터 전용: 관리자 계정 CRUD ===

    @GetMapping("/admins")
    public ResponseEntity<List<Admin>> getAdminList() {
        List<Admin> admins = adminService.findAllAdmins();
        // 비밀번호 제거 후 응답
        admins.forEach(a -> a.setApw(null));
        return ResponseEntity.ok(admins);
    }

    @GetMapping("/admins/{aid}")
    public ResponseEntity<?> getAdmin(@PathVariable("aid") String aid) {
        Admin admin = adminService.findById(aid);
        if (admin == null) {
            return ResponseEntity.notFound().build();
        }
        admin.setApw(null);
        return ResponseEntity.ok(admin);
    }

    @PostMapping("/admins")
    public ResponseEntity<Map<String, Object>> createAdmin(@RequestBody Admin admin) {
        Map<String, Object> result = new HashMap<>();

        if (adminService.existsById(admin.getAid())) {
            result.put("success", false);
            result.put("message", "이미 존재하는 아이디입니다.");
            return ResponseEntity.status(409).body(result);
        }

        adminService.create(admin);
        result.put("success", true);
        result.put("message", "관리자 계정이 생성되었습니다.");
        return ResponseEntity.status(201).body(result);
    }

    @PutMapping("/admins/{aid}")
    public ResponseEntity<Map<String, Object>> updateAdmin(
            @PathVariable("aid") String aid, @RequestBody Admin admin) {
        Map<String, Object> result = new HashMap<>();

        Admin existing = adminService.findById(aid);
        if (existing == null || !"ADMIN".equals(existing.getArole())) {
            result.put("success", false);
            result.put("message", "해당 관리자를 찾을 수 없습니다.");
            return ResponseEntity.notFound().build();
        }

        admin.setAid(aid);
        adminService.update(admin);
        result.put("success", true);
        result.put("message", "관리자 정보가 수정되었습니다.");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/admins/{aid}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable("aid") String aid) {
        Admin existing = adminService.findById(aid);
        if (existing == null || !"ADMIN".equals(existing.getArole())) {
            return ResponseEntity.notFound().build();
        }
        adminService.delete(aid);
        return ResponseEntity.noContent().build();
    }

    private String normalizeYn(String value) {
        if (value == null) {
            return "N";
        }
        return "Y".equalsIgnoreCase(value.trim()) ? "Y" : "N";
    }
}
