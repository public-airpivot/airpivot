package com.adderwave.airpivot.web.controller;

import java.io.PrintWriter;
import java.util.Map;

import com.adderwave.airpivot.web.config.WebSecurity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user") 
public class MyPageController {
	
	@Value("${api.user-url}")
	private String userUrl;

	@GetMapping("/myinfo")
    public String myinfocontroller(HttpSession session, Model m) {
		String id =  (String)session.getAttribute("id");
		
		Map<String, Object> user = WebClient.create(userUrl)
				.get()
				.uri(uriBuilder -> uriBuilder.path("/my/info")
	                    .queryParam("id", id).build())
	            .retrieve()
	            .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	            .block();

        m.addAttribute("user", user);
        return "user/myinfo";
    }
	
	@GetMapping("/mypage")
    public String mypagecontroller(HttpSession session, Model m) {
		if(session.getAttribute("loginMember") == null) {
			return "redirect:/user/login";
		}
        return "user/mypage";
    }
	
	@PostMapping("/myinfo/update")
	public void updateMember(@RequestParam Map<String, Object> params, HttpSession session, HttpServletResponse res) {
	    res.setContentType("text/html; charset=UTF-8");
	    PrintWriter pw = null;
	    
	    try {
	        pw = res.getWriter();
	        String id = (String) session.getAttribute("id");
	        params.put("id", id);
	        
	        String password = (String) params.get("password");
	        String password2 = (String) params.get("password2");

	        if (password != null && !password.isEmpty()) {
	            if (!password.equals(password2)) {
	                pw.print("<script>"
	                        + "alert('비밀번호가 일치하지 않습니다.');"
	                        + "history.go(-1);"
	                        + "</script>");
	                pw.flush();
	                return;
	            }
	        }

	        Map<String, String> response = WebClient.create(userUrl)
	                .put()
	                .uri("/my/update")
	                .bodyValue(params)
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
	                .block();
	        
	        String message = (response != null) ? response.get("result") : "수정 처리에 실패했습니다.";
	        
	        pw.print("<script>"
	                + "alert('" + message + "');"
	                + "location.href='/user/myinfo';"
	                + "</script>");
	        pw.flush();

	    } catch (Exception e) {
	        e.printStackTrace();
	        if (pw != null) {
	            pw.print("<script>"
	            		+ "alert('오류가 발생했습니다.');"
	            		+ "history.go(-1);"
	            		+ "</script>");
	            pw.flush();
	        }
	    } finally {
	        pw.close();
	    }
	}
	
	@GetMapping("/myinfo/deleteUser")
	public void deleteUser(HttpSession session, HttpServletResponse res) throws Exception {
	    String id = (String) session.getAttribute("id");
	    
	    WebClient.create(userUrl)
	            .delete()
	            .uri("/my/" + id)
	            .retrieve()
	            .toBodilessEntity()
	            .block();

	    // 같은 브라우저에 admin/master 세션이 공존할 수 있으므로 사용자 키만 제거해 전체 세션 무효화를 피한다.
	    for (String key : WebSecurity.USER_SESSION_KEYS) {
	        session.removeAttribute(key);
	    }

	    res.setContentType("text/html; charset=UTF-8");
	    PrintWriter pw = res.getWriter();
	    pw.print("<script>"
	    		+ "alert('탈퇴가 완료되었습니다.');"
	    		+ "location.href='/';"
	    		+ "</script>");
	    pw.flush();
	}
}
