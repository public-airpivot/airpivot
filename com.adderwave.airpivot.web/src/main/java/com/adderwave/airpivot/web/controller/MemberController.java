package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class MemberController {

	@Value("${api.user-url}")
	private String userApiUrl;

	@GetMapping("/member")
	public String member(Model model,
						 @RequestParam(value = "field", required = false) String field,
						 @RequestParam(value = "keyword", required = false) String keyword) {
		model.addAttribute("pageTitle", "회원관리");
		model.addAttribute("menuGroup", "회원관리");
		model.addAttribute("currentMenu", "정규회원");
		String searchField = normalizeField(field);
		String searchKeyword = normalizeKeyword(keyword);
		try {
			URI uri = buildMemberUri("/members", "정규", searchField, searchKeyword);
			List<Map<String, Object>> members = WebClient.create(userApiUrl)
					.get()
					.uri(uri)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			model.addAttribute("members", members);
			model.addAttribute("memberCount", members != null ? members.size() : 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		} catch (Exception e) {
			model.addAttribute("members", List.of());
			model.addAttribute("memberCount", 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		}
		return "admin/member";
	}

	@GetMapping("/member-view")
	public String memberView(@RequestParam("id") String id, Model model) {
		model.addAttribute("pageTitle", "회원 상세정보");
		model.addAttribute("menuGroup", "회원관리");
		model.addAttribute("currentMenu", "정규회원");
		try {
			Map<String, Object> member = WebClient.create(userApiUrl)
					.get()
					.uri("/members/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			model.addAttribute("member", member);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "admin/member_view";
	}

	@GetMapping("/member-update")
	public String memberUpdate(@RequestParam("id") String id, Model model) {
		model.addAttribute("pageTitle", "회원 상세정보");
		model.addAttribute("menuGroup", "회원관리");
		model.addAttribute("currentMenu", "정규회원");
		try {
			Map<String, Object> member = WebClient.create(userApiUrl)
					.get()
					.uri("/members/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			model.addAttribute("member", member);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "admin/member_update";
	}

	@PostMapping("/member-update")
	public String memberUpdateSubmit(@RequestParam("id") String id, @RequestParam("remarks") String remarks) {
		try {
			WebClient.create(userApiUrl)
					.put()
					.uri("/members/" + id + "/remarks")
					.bodyValue(Map.of("remarks", remarks))
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/member-view?id=" + id;
	}

	// --- 휴면회원 ---

	@GetMapping("/member-dormant")
	public String memberDormant(Model model,
								@RequestParam(value = "field", required = false) String field,
								@RequestParam(value = "keyword", required = false) String keyword) {
		model.addAttribute("pageTitle", "휴면회원");
		model.addAttribute("menuGroup", "회원관리");
		model.addAttribute("currentMenu", "휴면회원");
		String searchField = normalizeField(field);
		String searchKeyword = normalizeKeyword(keyword);
		try {
			List<Map<String, Object>> members = WebClient.create(userApiUrl)
					.get()
					.uri(buildMemberUri("/members/dormant", null, searchField, searchKeyword))
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			model.addAttribute("members", members);
			model.addAttribute("memberCount", members != null ? members.size() : 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		} catch (Exception e) {
			model.addAttribute("members", List.of());
			model.addAttribute("memberCount", 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		}
		return "admin/member_dormant";
	}

	@PostMapping("/member-to-dormant")
	public String toDormant(@RequestParam("id") String id) {
		try {
			WebClient.create(userApiUrl)
					.post()
					.uri("/members/" + id + "/dormant")
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/member";
	}

	@PostMapping("/member-restore")
	public String restoreFromDormant(@RequestParam("id") String id) {
		try {
			WebClient.create(userApiUrl)
					.post()
					.uri("/members/dormant/" + id + "/restore")
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/member";
	}

	// --- 탈퇴회원 ---

	@GetMapping("/member-withdrawn")
	public String memberWithdrawn(Model model,
								  @RequestParam(value = "field", required = false) String field,
								  @RequestParam(value = "keyword", required = false) String keyword) {
		model.addAttribute("pageTitle", "탈퇴회원");
		model.addAttribute("menuGroup", "회원관리");
		model.addAttribute("currentMenu", "탈퇴회원");
		String searchField = normalizeField(field);
		String searchKeyword = normalizeKeyword(keyword);
		try {
			List<Map<String, Object>> members = WebClient.create(userApiUrl)
					.get()
					.uri(buildMemberUri("/members/withdrawn", null, searchField, searchKeyword))
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			model.addAttribute("members", members);
			model.addAttribute("memberCount", members != null ? members.size() : 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		} catch (Exception e) {
			model.addAttribute("members", List.of());
			model.addAttribute("memberCount", 0);
			model.addAttribute("searchField", searchField);
			model.addAttribute("searchKeyword", searchKeyword);
		}
		return "admin/member_withdrawn";
	}

	@PostMapping("/member-withdraw")
	public String withdraw(@RequestParam("id") String id,
						   @RequestParam(value = "type", defaultValue = "강제탈퇴") String type,
						   @RequestParam(value = "reason", defaultValue = "") String reason) {
		try {
			WebClient.create(userApiUrl)
					.post()
					.uri("/members/" + id + "/withdraw")
					.bodyValue(Map.of("type", type, "reason", reason))
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/member";
	}

	private URI buildMemberUri(String path, String status, String field, String keyword) {
		UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(userApiUrl).path(path);
		if (status != null) {
			builder.queryParam("status", status);
		}
		if (keyword != null) {
			builder.queryParam("field", field != null ? field : "전체");
			builder.queryParam("keyword", keyword);
		}
		return builder.build().encode().toUri();
	}

	private String normalizeField(String field) {
		if (field == null || field.isBlank()) {
			return "전체";
		}
		return field;
	}

	private String normalizeKeyword(String keyword) {
		if (keyword == null) {
			return null;
		}
		String trimmed = keyword.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
