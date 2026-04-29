package com.adderwave.airpivot.web.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/admin")
public class HomePageController {

	@Value("${api.user-url}")
	private String apiUrl;

	@GetMapping("/homepage")
	public String homepage(Model model) {
		model.addAttribute("pageTitle", "메인 레이아웃 관리");
		model.addAttribute("currentMenu", "홈페이지관리");
		model.addAttribute("menuGroup", "메인 레이아웃 관리");
		model.addAttribute("categories", fetchCategories());
		model.addAttribute("mdList", fetchDisplayList("MD", null));
		return "admin/homepage";
	}

	@GetMapping("/homepage/hotel-sections")
	public String hotelMainSections(Model model) {
		model.addAttribute("pageTitle", "메인 숙소테마 노출");
		model.addAttribute("currentMenu", "메인 숙소테마 노출");
		model.addAttribute("menuGroup", "메인 레이아웃 관리");
		return "admin/homepage_hotel_sections";
	}

	private List<Map<String, Object>> fetchCategories() {
		try {
			List<Map<String, Object>> categories = WebClient.create(apiUrl)
					.get().uri("/product-categories")
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			return categories != null ? categories : List.of();
		} catch (Exception e) {
			return List.of();
		}
	}

	private List<Map<String, Object>> fetchDisplayList(String type, Long categoryId) {
		try {
			URI uri = UriComponentsBuilder
					.fromUriString(apiUrl).path("/product-displays")
					.queryParam("type", type)
					.queryParamIfPresent("categoryId", java.util.Optional.ofNullable(categoryId))
					.build().encode().toUri();
			List<Map<String, Object>> result = WebClient.create()
					.get().uri(uri)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			return result != null ? result : List.of();
		} catch (Exception e) {
			return List.of();
		}
	}
}
