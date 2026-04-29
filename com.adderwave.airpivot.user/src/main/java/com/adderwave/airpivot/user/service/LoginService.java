package com.adderwave.airpivot.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.mapper.LoginMapper;
import com.adderwave.airpivot.user.mapper.MemberMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginService {
	
	private final LoginMapper lm;
	private final PasswordEncoder passwordEncoder;
	private final MemberMapper mm;
	
	// 사용자 로그인
	public Member userLogin(String id, String password){
		Member mdto = lm.userLogin(id);
		if(mdto != null && passwordEncoder.matches(password, mdto.getPassword())) {
			return mdto;
		}
		return null;
	}
	
	// 카카오 사용자 확인
	public Member findKakao(String id) {
		return lm.userLogin(id);
	}
	
	// 카카오 회원가입
	@Transactional
	public void kakaoInsert(Member mdto) {
		mm.insert(mdto);
	}
	
	// 아이디 찾기
	public String findId (String name, String phone) {
		return lm.findId(name, phone);
	}
	
	// 회원 확인
	public Integer findUser (String id, String name, String phone) {
		return lm.findUser(id, name, phone);
	}
	
	// 비밀번호 변경
	@Transactional
	public void updatePw(String id, String newPw) {
	    String encodedPw = passwordEncoder.encode(newPw);
	    lm.updatePw(id, encodedPw);
	}
}
