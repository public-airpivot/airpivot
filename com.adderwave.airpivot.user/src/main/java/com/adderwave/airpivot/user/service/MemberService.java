package com.adderwave.airpivot.user.service;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.dto.MemberDormant;
import com.adderwave.airpivot.user.dto.MemberWithdrawn;
import com.adderwave.airpivot.user.mapper.MemberDormantMapper;
import com.adderwave.airpivot.user.mapper.MemberMapper;
import com.adderwave.airpivot.user.mapper.MemberWithdrawnMapper;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final MemberDormantMapper dormantMapper;
    private final MemberWithdrawnMapper withdrawnMapper;
    private final PasswordEncoder passwordEncoder;

    // ==========================================
    // [기존] 관리자 기능 - 정규회원
    // ==========================================
    public List<Member> getMembers(String status) {
        return memberMapper.findByStatus(status);
    }

    public List<Member> searchMembers(String status, String field, String keyword) {
        if (field == null || field.isBlank() || "전체".equals(field)) {
            return memberMapper.searchAll(status, keyword);
        }
        return switch (field) {
            case "아이디" -> memberMapper.searchById(status, keyword);
            case "이름" -> memberMapper.searchByName(status, keyword);
            case "휴대폰번호" -> memberMapper.searchByPhone(status, keyword);
            case "이메일" -> memberMapper.searchByEmail(status, keyword);
            default -> memberMapper.findByStatus(status);
        };
    }

    public Member getMember(String id) {
        return memberMapper.findById(id);
    }

    public void updateRemarks(String id, String remarks) {
        memberMapper.updateRemarks(id, remarks);
    }

    public long countByStatus(String status) {
        return memberMapper.countByStatus(status);
    }

    // ==========================================
    // [신규] 프론트엔드(User) 기능 - 회원가입
    // ==========================================
    
    // 1. 중복체크 (존재하면 true 반환하므로, !를 붙여서 없으면 사용가능(true)으로 반환)
    public boolean isIdAvailable(String id) {
        return !memberMapper.existsById(id);
    }

    // 2. 회원가입 실행
    @Transactional
    public void registerMember(Member member) {
        // 프론트에서 안 넘어오는 필수 데이터 강제 세팅
        member.setStatus("정규");
        member.setJoinDate(LocalDateTime.now());
        
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        
        memberMapper.insert(member);
    }

    // ==========================================
    // [기존] 관리자 기능 - 휴면/탈퇴 회원 (건드리지 않음)
    // ==========================================
    public List<MemberDormant> getDormantMembers() {
        return mergeDormantMembers(dormantMapper.findAll(), memberMapper.findByStatus("휴면"));
    }

    public List<MemberDormant> searchDormantMembers(String field, String keyword) {
        List<MemberDormant> stored;
        if (field == null || field.isBlank() || "전체".equals(field)) {
            stored = dormantMapper.searchAll(keyword);
        } else {
            stored = switch (field) {
                case "아이디" -> dormantMapper.searchById(keyword);
                case "이름" -> dormantMapper.searchByName(keyword);
                default -> dormantMapper.findAll();
            };
        }
        return mergeDormantMembers(stored, searchMembersByField("휴면", field, keyword));
    }

    public MemberDormant getDormantMember(String id) {
        return dormantMapper.findById(id);
    }

    public long countDormant() {
        return getDormantMembers().size();
    }

    @Transactional
    public void toDormant(String id) {
        Member member = memberMapper.findById(id);
        MemberDormant dormant = new MemberDormant();
        dormant.setId(member.getId());
        dormant.setPassword(member.getPassword());
        dormant.setName(member.getName());
        dormant.setDormantDate(LocalDateTime.now());
        dormantMapper.insert(dormant);
        memberMapper.deleteById(id);
    }

    @Transactional
    public void restoreFromDormant(String id) {
        MemberDormant dormant = dormantMapper.findById(id);
        Member member = new Member();
        member.setId(dormant.getId());
        member.setPassword(dormant.getPassword());
        member.setName(dormant.getName());
        member.setStatus("정규");
        member.setJoinDate(LocalDateTime.now());
        memberMapper.insert(member);
        dormantMapper.deleteById(id);
    }

    public List<MemberWithdrawn> getWithdrawnMembers() {
        return mergeWithdrawnMembers(withdrawnMapper.findAll(), memberMapper.findByStatus("탈퇴"));
    }

    public List<MemberWithdrawn> searchWithdrawnMembers(String field, String keyword) {
        List<MemberWithdrawn> stored;
        if (field == null || field.isBlank() || "전체".equals(field)) {
            stored = withdrawnMapper.searchAll(keyword);
        } else {
            stored = switch (field) {
                case "아이디" -> withdrawnMapper.searchById(keyword);
                case "탈퇴유형" -> withdrawnMapper.searchByType(keyword);
                case "탈퇴사유" -> withdrawnMapper.searchByReason(keyword);
                default -> withdrawnMapper.findAll();
            };
        }
        List<Member> fallback = ("탈퇴유형".equals(field) || "탈퇴사유".equals(field))
                ? List.of()
                : searchMembersByField("탈퇴", field, keyword);
        return mergeWithdrawnMembers(stored, fallback);
    }

    public long countWithdrawn() {
        return getWithdrawnMembers().size();
    }

    @Transactional
    public void withdraw(String id, String type, String reason) {
        MemberWithdrawn withdrawn = new MemberWithdrawn();
        withdrawn.setId(id);
        withdrawn.setWithdrawalDate(LocalDateTime.now());
        withdrawn.setWithdrawalType(type);
        withdrawn.setWithdrawalReason(reason);
        withdrawnMapper.insert(withdrawn);

        if (memberMapper.existsById(id)) {
            memberMapper.deleteById(id);
        }
        if (dormantMapper.existsById(id)) {
            dormantMapper.deleteById(id);
        }
    }

    private List<Member> searchMembersByField(String status, String field, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return memberMapper.findByStatus(status);
        }
        if (field == null || field.isBlank() || "전체".equals(field)) {
            return memberMapper.searchAll(status, keyword);
        }
        return switch (field) {
            case "아이디" -> memberMapper.searchById(status, keyword);
            case "이름" -> memberMapper.searchByName(status, keyword);
            case "휴대폰번호" -> memberMapper.searchByPhone(status, keyword);
            case "이메일" -> memberMapper.searchByEmail(status, keyword);
            default -> memberMapper.findByStatus(status);
        };
    }

    private List<MemberDormant> mergeDormantMembers(List<MemberDormant> stored, List<Member> fallbackMembers) {
        Map<String, MemberDormant> merged = new LinkedHashMap<>();
        for (MemberDormant dormant : stored) {
            merged.put(dormant.getId(), dormant);
        }
        for (Member member : fallbackMembers) {
            merged.putIfAbsent(member.getId(), toDormantFallback(member));
        }
        List<MemberDormant> result = new ArrayList<>(merged.values());
        result.sort(Comparator.comparing(MemberDormant::getDormantDate,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    private List<MemberWithdrawn> mergeWithdrawnMembers(List<MemberWithdrawn> stored, List<Member> fallbackMembers) {
        Map<String, MemberWithdrawn> merged = new LinkedHashMap<>();
        for (MemberWithdrawn withdrawn : stored) {
            merged.put(withdrawn.getId(), withdrawn);
        }
        for (Member member : fallbackMembers) {
            merged.putIfAbsent(member.getId(), toWithdrawnFallback(member));
        }
        List<MemberWithdrawn> result = new ArrayList<>(merged.values());
        result.sort(Comparator.comparing(MemberWithdrawn::getWithdrawalDate,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    private MemberDormant toDormantFallback(Member member) {
        MemberDormant dormant = new MemberDormant();
        dormant.setId(member.getId());
        dormant.setPassword(member.getPassword());
        dormant.setName(member.getName());
        dormant.setDormantDate(member.getLastLogin() != null ? member.getLastLogin() : member.getJoinDate());
        return dormant;
    }

    private MemberWithdrawn toWithdrawnFallback(Member member) {
        MemberWithdrawn withdrawn = new MemberWithdrawn();
        withdrawn.setId(member.getId());
        withdrawn.setWithdrawalDate(member.getLastLogin() != null ? member.getLastLogin() : member.getJoinDate());
        withdrawn.setWithdrawalType(member.getStatus());
        withdrawn.setWithdrawalReason(member.getRemarks());
        return withdrawn;
    }
}
