package com.adderwave.airpivot.web.controller;

import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletRequest;


@Controller
@RequestMapping("/user")
public class CorpController {

	private static final Set<String> ALLOWED_CORP_SECTIONS = Set.of(
			"termsUse", "termsTravel", "termsPrivacy", "refundPolicy", "paymentInfo", "corpIntro"
	);

	@Value("${api.user-url}")
	private String apiUrl;

	@GetMapping("/corp")
    public String corp(Model m) {
		try {
	        Map<String, Object> corp = WebClient.create(apiUrl)
	                .get()
	                .uri("/corp-info")
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	                .block();

	        m.addAttribute("corp", corp != null ? corp : Map.of());

	    } catch (Exception e) {
	        e.printStackTrace();
	        m.addAttribute("corp", Map.of());
	    }
        return "user/corp";
    }
	
	@GetMapping({"/privacy", "/terms-use", "/terms-travel", "/refund-policy"})
	public String policy(HttpServletRequest req, Model m) {
	    String uri = req.getRequestURI();
	    
	    try {
	        Map<String, Object> corp = WebClient.create(apiUrl)
	                .get()
	                .uri("/corp-info")
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	                .block();

	        if (corp == null) corp = Map.of();

	        String title = "";
	        String content = "";

	        if (uri.endsWith("/privacy")) {
	            title = "개인정보처리방침";
	            content = String.valueOf(corp.get("termsPrivacy"));
	        } else if (uri.endsWith("/terms-use")) {
	            title = "이용약관";
	            content = String.valueOf(corp.get("termsUse"));
	        } else if (uri.endsWith("/terms-travel")) {
	            title = "여행약관";
	            content = String.valueOf(corp.get("termsTravel"));
	        } else if (uri.endsWith("/refund-policy")) {
	            title = "환불규정";
	            content = String.valueOf(corp.get("refundPolicy"));
	        }

	        m.addAttribute("title", title);
	        m.addAttribute("content", content);
	        m.addAttribute("corp", corp);

	    } catch (Exception e) {
	        e.printStackTrace();
	        m.addAttribute("corp", Map.of());
	    }
	    return "user/privacy";
	}

	// 호텔 결제 모달 등에서 same-origin JSON으로 약관 섹션을 가져가기 위한 프록시
	@GetMapping("/api/corp-section")
	@ResponseBody
	public Map<String, Object> corpSectionJson(@RequestParam("type") String type) {
		if (!ALLOWED_CORP_SECTIONS.contains(type)) {
			return Map.of("type", type, "content", "", "error", "invalid_type");
		}
		try {
			Map<String, Object> corp = WebClient.create(apiUrl)
					.get()
					.uri("/corp-info")
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();

			Object raw = corp != null ? corp.get(type) : null;
			String content = (raw == null || "null".equals(String.valueOf(raw))) ? "" : String.valueOf(raw);
			return Map.of("type", type, "content", content);
		} catch (Exception e) {
			return Map.of("type", type, "content", "", "error", "fetch_failed");
		}
	}
}
