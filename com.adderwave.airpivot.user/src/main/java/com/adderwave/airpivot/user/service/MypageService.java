package com.adderwave.airpivot.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.mapper.MypageMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MypageService {
	
	private final MypageMapper mm;
	private final PasswordEncoder passwordEncoder;
	
	public Member userSelect(String id){
		return mm.userSelect(id);
	}
	
	public Integer userUpdate(Member member) {
		if (member.getPassword() != null && !member.getPassword().isEmpty()) {
	        String encodedPassword = passwordEncoder.encode(member.getPassword());
	        member.setPassword(encodedPassword);
	    }
	    return mm.userUpdate(member);
	}
	
    public Integer userDelete(String id) {
        return mm.userDelete(id);
    }
}
