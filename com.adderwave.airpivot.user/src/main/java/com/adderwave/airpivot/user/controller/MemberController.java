package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.dto.MemberDormant;
import com.adderwave.airpivot.user.dto.MemberWithdrawn;
import com.adderwave.airpivot.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // --- 정규회원 (기존) ---
    @GetMapping("/members")
    public List<Member> getMembers(
            @RequestParam(value = "status", defaultValue = "정규") String status,
            @RequestParam(value = "field", required = false) String field,
            @RequestParam(value = "keyword", required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return memberService.searchMembers(status, field, keyword);
        }
        return memberService.getMembers(status);
    }

    @GetMapping("/members/{id}")
    public ResponseEntity<Member> getMember(@PathVariable("id") String id) {
        Member member = memberService.getMember(id);
        return member != null ? ResponseEntity.ok(member) : ResponseEntity.notFound().build();
    }

    @PutMapping("/members/{id}/remarks")
    public ResponseEntity<Map<String, String>> updateRemarks(@PathVariable("id") String id, @RequestBody Map<String, String> body) {
        memberService.updateRemarks(id, body.get("remarks"));
        return ResponseEntity.ok(Map.of("result", "수정 완료"));
    }

    @GetMapping("/members/count")
    public Map<String, Long> count() {
        return Map.of(
                "regular", memberService.countByStatus("정규"),
                "dormant", memberService.countDormant(),
                "withdrawn", memberService.countWithdrawn()
        );
    }

    // ==========================================
    // [신규] 프론트엔드(User) 회원가입 전용 API
    // ==========================================
    
    // 1. 중복 체크 API
    @GetMapping("/members/check-id")
    public ResponseEntity<Map<String, Boolean>> checkId(@RequestParam("id") String id) {
        boolean isAvailable = memberService.isIdAvailable(id);
        return ResponseEntity.ok(Map.of("available", isAvailable));
    }

    // 2. 회원가입 전송 API
    @PostMapping("/members/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Member member) {
        memberService.registerMember(member);
        return ResponseEntity.status(201).body(Map.of("result", "회원가입이 완료되었습니다."));
    }


    // --- 휴면회원 (기존) ---
    @GetMapping("/members/dormant")
    public List<MemberDormant> getDormantMembers(
            @RequestParam(value = "field", required = false) String field,
            @RequestParam(value = "keyword", required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return memberService.searchDormantMembers(field, keyword);
        }
        return memberService.getDormantMembers();
    }

    @GetMapping("/members/dormant/{id}")
    public ResponseEntity<MemberDormant> getDormantMember(@PathVariable("id") String id) {
        MemberDormant d = memberService.getDormantMember(id);
        return d != null ? ResponseEntity.ok(d) : ResponseEntity.notFound().build();
    }

    @PostMapping("/members/{id}/dormant")
    public ResponseEntity<Map<String, String>> toDormant(@PathVariable("id") String id) {
        memberService.toDormant(id);
        return ResponseEntity.status(201).body(Map.of("result", "휴면 전환 완료"));
    }

    @PostMapping("/members/dormant/{id}/restore")
    public ResponseEntity<Map<String, String>> restoreFromDormant(@PathVariable("id") String id) {
        memberService.restoreFromDormant(id);
        return ResponseEntity.status(201).body(Map.of("result", "복귀 완료 - 추가 정보 입력 필요"));
    }

    // --- 탈퇴회원 (기존) ---
    @GetMapping("/members/withdrawn")
    public List<MemberWithdrawn> getWithdrawnMembers(
            @RequestParam(value = "field", required = false) String field,
            @RequestParam(value = "keyword", required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return memberService.searchWithdrawnMembers(field, keyword);
        }
        return memberService.getWithdrawnMembers();
    }

    @PostMapping("/members/{id}/withdraw")
    public ResponseEntity<Map<String, String>> withdraw(@PathVariable("id") String id, @RequestBody Map<String, String> body) {
        memberService.withdraw(id, body.getOrDefault("type", "강제탈퇴"), body.getOrDefault("reason", ""));
        return ResponseEntity.status(201).body(Map.of("result", "탈퇴 처리 완료"));
    }
}
