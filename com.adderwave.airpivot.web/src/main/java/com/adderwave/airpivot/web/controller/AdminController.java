package com.adderwave.airpivot.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import com.adderwave.airpivot.web.config.WebSecurity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

	@Value("${api.user-url}")
	private String userApiUrl;

	@PostMapping("/admin/loginok")
	public String loginok(@RequestParam("username") String username, @RequestParam("password") String password, HttpSession session) {
		try {
			Map result = WebClient.create(userApiUrl)
					.post()
					.uri("/auth/login")
					.bodyValue(Map.of("username", username, "password", password))
					.retrieve()
					.bodyToMono(Map.class)
					.block();

			if (result != null && Boolean.TRUE.equals(result.get("success"))) {
				UsernamePasswordAuthenticationToken authToken =
						new UsernamePasswordAuthenticationToken(username, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
				SecurityContextHolder.getContext().setAuthentication(authToken);
				session.setAttribute(WebSecurity.ADMIN_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
				session.setAttribute("adminUser", username);
				session.setAttribute("adminName", result.get("name"));
				session.setAttribute("adminEmail", result.get("email"));
				return "redirect:/admin/index";
			}
		} catch (Exception e) {
			// 401은 로그인 실패 — 정상 흐름이므로 로깅 불필요
		}
		return "redirect:/admin/login?error";
	}

	@GetMapping("/admin/index")
	public String index(Model model) {
		model.addAttribute("pageTitle", "대시보드");
		return "admin/index";
	}

	@GetMapping("/admin/login")
	public String login() {
		return "admin/admin_login";
	}

	
	@GetMapping("/admin/corp-info")
	public String corpInfo(Model model) {
		model.addAttribute("pageTitle", "회사정보");
		model.addAttribute("menuGroup", "설정관리");
		model.addAttribute("currentMenu", "회사정보");

		try {
            // CorpInfo.class 대신 Map.class 로 받습니다!
			Map corpData = WebClient.create(userApiUrl)
					.get()
					.uri("/corp-info")
					.retrieve()
					.bodyToMono(Map.class) 
					.block();
			
			model.addAttribute("corpData", corpData);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return "admin/corp_info";
	}

	@GetMapping("/admin/change-password")
	public String changePassword(Model model) {
		model.addAttribute("pageTitle", "비밀번호 변경");
		return "admin/change_password";
	}

	@PostMapping("/admin/change-password")
	public String changePasswordSubmit(@RequestParam("currentPassword") String currentPassword,
									   @RequestParam("newPassword") String newPassword,
									   @RequestParam("confirmPassword") String confirmPassword,
									   HttpSession session, RedirectAttributes ra) {
		if (!newPassword.equals(confirmPassword)) {
			ra.addFlashAttribute("error", "새 비밀번호가 일치하지 않습니다.");
			return "redirect:/admin/change-password";
		}
		if (newPassword.length() < 4) {
			ra.addFlashAttribute("error", "새 비밀번호는 4자 이상이어야 합니다.");
			return "redirect:/admin/change-password";
		}

		String username = (String) session.getAttribute("adminUser");
		try {
			Map<String, Object> result = WebClient.create(userApiUrl)
					.put()
					.uri("/auth/change-password")
					.contentType(org.springframework.http.MediaType.APPLICATION_JSON)
					.bodyValue(Map.of("username", username, "currentPassword", currentPassword, "newPassword", newPassword))
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();

			if (result != null && Boolean.TRUE.equals(result.get("success"))) {
				ra.addFlashAttribute("success", "비밀번호가 변경되었습니다.");
			} else {
				String msg = result != null && result.get("message") != null ? (String) result.get("message") : "비밀번호 변경에 실패했습니다.";
				ra.addFlashAttribute("error", msg);
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "현재 비밀번호가 올바르지 않습니다.");
		}
		return "redirect:/admin/change-password";
	}

	@GetMapping("/admin/sample")
	public String sample(Model model) {
		model.addAttribute("pageTitle", "샘플");
		return "admin/sample";
	}
	
}
