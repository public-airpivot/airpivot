package com.adderwave.airpivot.user.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.service.MypageService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/my")
@RequiredArgsConstructor
public class MypageController {
	
	private final MypageService ms;
	
	@GetMapping("/info")
	public Member myInfo(@RequestParam("id") String id) {
		return ms.userSelect(id);
	}
	
	@PutMapping("/update")
	public ResponseEntity<Map<String, Object>> update(@RequestBody Member member) {
	    Integer result = ms.userUpdate(member);
	    if (result > 0) {
	        return ResponseEntity.ok(Map.of("result", "회원 정보 수정 완료"));
	    } else {
	        return ResponseEntity.badRequest().body(Map.of("result", "수정 실패"));
	    }
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable("id") String id) {
	    Integer result = ms.userDelete(id);
	    return ResponseEntity.noContent().build();
	}
}
