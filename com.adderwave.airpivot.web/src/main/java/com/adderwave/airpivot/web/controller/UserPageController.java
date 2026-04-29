package com.adderwave.airpivot.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;

@Controller
public class UserPageController {

	@Value("${api.user-url}")
	private String apiUrl;

	@Value("${api.api-url}")
	private String apiModuleUrl;

	@GetMapping("/")
	public String root() {
		return "user/index";
	}

	@GetMapping("/user/index")
	public String userIndex() {
		return "user/index";
	}

	@GetMapping("/user/booking-lookup")
	public String bookingLookup() {
		return "user/booking-lookup";
	}

	@GetMapping("/api/categories")
	@ResponseBody
	public List<Map<String, Object>> categories() {
		return WebClient.create(apiUrl)
				.get()
				.uri("/product-categories")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
	}

	@GetMapping("/api/product-regions")
	@ResponseBody
	public List<Map<String, Object>> productRegions() {
		return WebClient.create(apiUrl)
				.get()
				.uri("/product-regions")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
	}

	@GetMapping("/api/user/me")
	@ResponseBody
	public java.util.Map<String, Object> currentUser(jakarta.servlet.http.HttpSession session) {
		java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
		Object member = session.getAttribute("loginMember");
		if (member instanceof java.util.Map) {
			@SuppressWarnings("unchecked")
			java.util.Map<String, Object> m = (java.util.Map<String, Object>) member;
			result.put("id", m.get("id"));
			result.put("name", m.get("name"));
			result.put("phone", m.get("phone"));
			result.put("email", m.get("email"));
		} else {
			result.put("id", null);
		}
		return result;
	}

	@GetMapping("/api/md-recommend")
	@ResponseBody
	public List<Map<String, Object>> mdRecommend() {
		return WebClient.create(apiUrl)
				.get()
				.uri("/product-displays?type=MD&forUser=true")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
	}

	/**
	 * KTX 역 목록 프록시 — 메인 hero / 2차 검색창의 KTX 역 선택 picker용.
	 * api 모듈(14580)의 /ktx/stations 를 그대로 릴레이. KtxController와 동일한
	 * 데이터 소스를 사용해 매커니즘 일관성 유지 (kyb의 KtxController는 0줄 수정).
	 */
	@GetMapping("/api/ktx-stations")
	@ResponseBody
	public List<String> ktxStations() {
		return WebClient.create(apiModuleUrl)
				.get()
				.uri("/ktx/stations")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<String>>() {})
				.block();
	}
}
