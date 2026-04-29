package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class ProductDisplayController {

	@Value("${api.user-url}")
	private String apiUrl;

	// ===== MD추천상품 관리 =====
	@GetMapping("/md-product")
	public String mdProduct(Model model) {
		model.addAttribute("pageTitle", "MD추천상품 관리");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "MD추천상품 관리");
		model.addAttribute("displayType", "MD");
		model.addAttribute("categories", fetchCategories());
		model.addAttribute("displayList", fetchDisplayList("MD", null));
		return "admin/md_product";
	}

	// ===== 카테고리별 추천상품 관리 =====
	@GetMapping("/cate-product")
	public String cateProduct(Model model,
							  @RequestParam(value = "categoryId", required = false) Long categoryId) {
		model.addAttribute("pageTitle", "카테고리별 추천상품 관리");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리별 추천상품 관리");
		model.addAttribute("displayType", "CATEGORY");

		List<Map<String, Object>> categories = fetchCategories();
		model.addAttribute("categories", categories);

		// 카테고리 미선택 시 첫번째 카테고리 자동 선택
		Long selectedCategoryId = categoryId;
		if (selectedCategoryId == null && !categories.isEmpty()) {
			selectedCategoryId = Long.parseLong(categories.get(0).get("category_id").toString());
		}
		model.addAttribute("selectedCategoryId", selectedCategoryId);

		String selectedCategoryName = "";
		for (Map<String, Object> c : categories) {
			if (selectedCategoryId != null && selectedCategoryId.toString().equals(c.get("category_id").toString())) {
				selectedCategoryName = (String) c.get("category_name");
				break;
			}
		}
		model.addAttribute("selectedCategoryName", selectedCategoryName);
		model.addAttribute("displayList", fetchDisplayList("CATEGORY", selectedCategoryId));
		return "admin/cate_product";
	}

	// ===== 프록시 API =====
	@PostMapping("/product-display/add")
	@ResponseBody
	public Map<String, String> addDisplay(@RequestBody Map<String, Object> body) {
		try {
			WebClient.create(apiUrl)
					.post()
					.uri("/product-displays")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@DeleteMapping("/product-display/remove")
	@ResponseBody
	public Map<String, String> removeDisplay(@RequestBody Map<String, Object> body) {
		try {
			WebClient.create(apiUrl)
					.method(org.springframework.http.HttpMethod.DELETE)
					.uri("/product-displays")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@PutMapping("/product-display/reorder")
	@ResponseBody
	public Map<String, String> reorderDisplay(@RequestBody Map<String, Object> body) {
		try {
			WebClient.create(apiUrl)
					.put()
					.uri("/product-displays/reorder")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@GetMapping("/product-display/search")
	@ResponseBody
	public List<Map<String, Object>> searchProducts(
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "category", required = false) String category,
			@RequestParam(value = "sort", required = false) String sort) {
		URI uri = org.springframework.web.util.UriComponentsBuilder
				.fromUriString(apiUrl).path("/products")
				.queryParam("includeHidden", false)
				.queryParam("status", "판매중")
				.queryParamIfPresent("keyword", java.util.Optional.ofNullable(keyword))
				.queryParamIfPresent("category", java.util.Optional.ofNullable(category))
				.queryParamIfPresent("sort", java.util.Optional.ofNullable(sort))
				.build().encode().toUri();
		List<Map<String, Object>> result = WebClient.create()
				.get().uri(uri)
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
		return result != null ? result : List.of();
	}

	private List<Map<String, Object>> fetchCategories() {
		List<Map<String, Object>> categories = WebClient.create(apiUrl)
				.get().uri("/product-categories")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
		return categories != null ? categories : List.of();
	}

	private List<Map<String, Object>> fetchDisplayList(String type, Long categoryId) {
		URI uri = org.springframework.web.util.UriComponentsBuilder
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
	}
}
