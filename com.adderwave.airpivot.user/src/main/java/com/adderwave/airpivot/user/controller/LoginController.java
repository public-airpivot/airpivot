package com.adderwave.airpivot.user.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.adderwave.airpivot.user.dto.Member;
import com.adderwave.airpivot.user.service.LoginService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class LoginController {

	private final LoginService ls;
	private final PasswordEncoder passwordEncoder;
	
	// 카카오
	private final String KakaoClientId = "9f415dcda8879eb0baae2327a1c51dda";
	private final String KakaoRedirectUri = "http://localhost:8080/user/kakao/login";
	private final String KakaoClientSecret = "JVlql7HK7vc1je0UeHEcuQH6UbcvceCb";
	
	// 네이버
	private final String NaverClientId = "ytIU70DGTK7cPxA8a37F";
	private final String NaverRedirectUri = "http://localhost:8080/user/naver/login";
	private final String NaverClientSecret = "fmGkfKYm2k";
	
	// 사용자 로그인
	@PostMapping("/login")
    public ResponseEntity<Member> userLogin(@RequestParam("id") String id, 
    		@RequestParam("password") String password) {
        Member mdto = ls.userLogin(id, password);
        if(mdto != null) {
        	return ResponseEntity.ok(mdto);
        }
        else {
        	return ResponseEntity.status(401).build();
        }
    }
	
	// 카카오 로그인
	@GetMapping("/kakao/login")
	public ResponseEntity<Member> kakaoLogin(@RequestParam("code")String code){
		try {
            Map tokenResponse = WebClient.create("https://kauth.kakao.com")
                    .post()
                    .uri("/oauth/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData("grant_type", "authorization_code")
                            .with("client_id", KakaoClientId)
                            .with("redirect_uri", KakaoRedirectUri)
                            .with("code", code)
                    		.with("client_secret", KakaoClientSecret))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String accessToken = (String) tokenResponse.get("access_token");

            Map userInfoResponse = WebClient.create("https://kapi.kakao.com")
                    .post()
                    .uri("/v2/user/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            Map<String, Object> properties = (Map<String, Object>) userInfoResponse.get("properties");
            String kakaoId = String.valueOf(userInfoResponse.get("id"));
            String nickname = properties != null ? (String) properties.get("nickname") : "카카오유저";
            String password = java.util.UUID.randomUUID().toString();

            Member mdto = new Member();
            mdto.setId("K_" + kakaoId);
            mdto.setName(nickname);
            mdto.setPassword(passwordEncoder.encode(password));
            
            Member user = ls.findKakao(mdto.getId());
            if(user != null) {
            	mdto = user;
            }
            else {
            	ls.kakaoInsert(mdto);
            }
            return ResponseEntity.ok(mdto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).build();
        }
	}
	
	// 네이버 로그인
	@GetMapping("/naver/login")
	public ResponseEntity<Member> naverLogin(@RequestParam("code")String code, @RequestParam("state")String state){
		try {
			Map tokenResponse = WebClient.create("https://nid.naver.com")
					.post()
					.uri("/oauth2.0/token")
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(BodyInserters.fromFormData("grant_type", "authorization_code")
							.with("client_id", NaverClientId)
							.with("client_secret", NaverClientSecret)
							.with("code", code)
							.with("state", state))
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			
			String accessToken = (String) tokenResponse.get("access_token");
			
			Map userInfoResponse = WebClient.create("https://openapi.naver.com")
					.post()
					.uri("/v1/nid/me")
					.header("Authorization", "Bearer " + accessToken)
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			
			Map<String, Object> response = (Map<String, Object>) userInfoResponse.get("response");
			String naverId = response != null ? (String) response.get("id") : "네이버아이디";
			String nickname = response != null ? (String) response.get("name") : "네이버유저";
			String password = java.util.UUID.randomUUID().toString();
			
			Member mdto = new Member();
			mdto.setId("N_" + naverId);
			mdto.setName(nickname);
			mdto.setPassword(passwordEncoder.encode(password));
			
			Member user = ls.findKakao(mdto.getId());
			if(user != null) {
				mdto = user;
			}
			else {
				ls.kakaoInsert(mdto);
			}
			return ResponseEntity.ok(mdto);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(401).build();
		}
	}
	
	private void applyLoginSession(HttpSession session, Map<?, ?> userInfo) {
        session.setAttribute("loginMember", userInfo);

        String loginId = pickString(userInfo, "id", "memberId", "mid", "userId", "mId");
        String loginName = pickString(userInfo, "name", "memberName", "mname", "userName");
        String loginPhone = pickString(userInfo, "phone", "hp", "tel", "mobile", "mhp", "buyerphone");
        String loginEmail = pickString(userInfo, "email", "memberEmail", "mail", "memail", "buyeremail");

        // 기존 호환용
        session.setAttribute("id", loginId);
        session.setAttribute("name", loginName);

        // 패키지 예약 / 이니시스용 추가 키
        session.setAttribute("loginId", loginId);
        session.setAttribute("loginName", loginName);
        session.setAttribute("loginPhone", loginPhone);
        session.setAttribute("loginEmail", loginEmail);
    }

    private String pickString(Map<?, ?> map, String... keys) {
        if (map == null || keys == null) {
            return "";
        }

        for (String key : keys) {
            Object value = map.get(key);
            if (value != null) {
                String str = String.valueOf(value).trim();
                if (!str.isEmpty()) {
                    return str;
                }
            }
        }
        return "";
    }
    
    // 아이디 찾기
    @PostMapping("/find/id")
    public ResponseEntity<String> findId(@RequestParam("name") String name, 
            @RequestParam("phone") String phone) {
    	
    	String findId = ls.findId(name, phone);
		return ResponseEntity.ok(findId);
    }
    
    // 회원 찾기
    @PostMapping("/find/user")
    public ResponseEntity<Integer> findUser(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("phone") String phone){
    	Integer findUser = ls.findUser(id, name, phone);
    	return ResponseEntity.ok(findUser);
    }
    
    // 비밀번호 변경
    @PostMapping("/update/pw")
    public ResponseEntity<Map<String, String>> updatePw(@RequestParam("id") String id, @RequestParam("newPw") String newPw) {
            ls.updatePw(id, newPw);
            return ResponseEntity.status(201).body(Map.of("result", "비밀번호 수정 완료"));
    }
}
