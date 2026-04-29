package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.client.MultipartBodyBuilder;

import jakarta.annotation.PostConstruct;
import org.springframework.web.reactive.function.client.ExchangeStrategies;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class ProductController {

	@Value("${api.user-url}")
	private String apiUrl;

	private WebClient wc;

	@PostConstruct
	void initWebClient() {
		this.wc = WebClient.builder()
				.baseUrl(apiUrl)
				.exchangeStrategies(ExchangeStrategies.builder()
						.codecs(c -> c.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
						.build())
				.build();
	}

	@GetMapping("/product")
	public String product(Model model,
						  @RequestParam(value = "tab", required = false, defaultValue = "general") String tab,
						  @RequestParam(value = "category", required = false) String category,
						  @RequestParam(value = "region", required = false) String region,
						  @RequestParam(value = "status", required = false) String status,
						  @RequestParam(value = "closeReason", required = false) String closeReason,
						  @RequestParam(value = "keyword", required = false) String keyword,
						  @RequestParam(value = "page", required = false, defaultValue = "1") int page,
						  @RequestParam(value = "expiringDays", required = false) Integer expiringDays,
						  @RequestParam(value = "sort", required = false, defaultValue = "latest") String sort,
						  @RequestParam(value = "includeHidden", required = false, defaultValue = "true") boolean includeHidden,
						  @RequestParam(value = "visibleOnly", required = false) String visibleOnly) {
		model.addAttribute("pageTitle", "상품관리");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "상품리스트");

		String currentTab = "expiring".equals(tab) ? "expiring" : "general";
		String currentCategory = normalize(category);
		String currentRegion = normalize(region);
		String searchKeyword = normalize(keyword);
		String currentStatus = null;
		String currentCloseReason = null;
		Integer currentExpiringDays = null;

		if ("expiring".equals(currentTab)) {
			currentExpiringDays = normalizeExpiringDays(expiringDays);
		} else if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
			currentStatus = null;
		} else if (!"ALL".equalsIgnoreCase(status)) {
			currentStatus = status;
		}
		if ("판매마감".equals(currentStatus)) {
			currentCloseReason = normalizeCloseReason(closeReason);
		}

		try {
			List<Map<String, Object>> allProducts;
			Map<String, Object> counts;

			if ("expiring".equals(currentTab)) {
				allProducts = wc.get()
						.uri(buildProductListUri(currentCategory, currentRegion, null, searchKeyword,
								null, true, sort, null, null))
						.retrieve()
						.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
						.block();
				if (allProducts == null) allProducts = List.of();

				java.time.LocalDate today = java.time.LocalDate.now();
				counts = new HashMap<>();
				counts.put("expiring15", countExpiring(allProducts, today, 15));
				counts.put("expiring30", countExpiring(allProducts, today, 30));
				counts.put("expiring60", countExpiring(allProducts, today, 60));

				int days = currentExpiringDays != null ? currentExpiringDays : 30;
				java.time.LocalDate limit = today.plusDays(days);
				allProducts = new java.util.ArrayList<>(allProducts.stream()
						.filter(p -> "판매중".equals(p.get("status"))
								&& "Y".equals(p.get("visible"))
								&& p.get("sale_end_date") != null
								&& isDateWithin(p.get("sale_end_date"), today, limit))
						.toList());
			} else {
				allProducts = wc.get()
						.uri(buildProductListUri(currentCategory, currentRegion, null, searchKeyword,
								null, includeHidden, sort, visibleOnly, null))
						.retrieve()
						.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
						.block();
				if (allProducts == null) allProducts = List.of();

				counts = new HashMap<>();
				counts.put("total", (long) allProducts.size());
				counts.put("selling", allProducts.stream().filter(p -> "판매중".equals(p.get("status"))).count());
				counts.put("waiting", allProducts.stream().filter(p -> "판매대기".equals(p.get("status"))).count());
				counts.put("stopped", allProducts.stream().filter(p -> "판매일시중지".equals(p.get("status"))).count());
				counts.put("closed", allProducts.stream().filter(p -> "판매마감".equals(p.get("status"))).count());
				counts.put("hidden", allProducts.stream().filter(p -> "N".equals(p.get("visible"))).count());

				if (currentStatus != null) {
					String st = currentStatus;
					allProducts = new java.util.ArrayList<>(allProducts.stream()
							.filter(p -> st.equals(p.get("status"))).toList());
				}
				if ("판매마감".equals(currentStatus) && currentCloseReason != null) {
					String cr = currentCloseReason;
					if ("기타".equals(cr)) {
						allProducts = new java.util.ArrayList<>(allProducts.stream()
								.filter(p -> "기타".equals(p.get("close_reason")) || "수동마감".equals(p.get("close_reason"))).toList());
					} else {
						allProducts = new java.util.ArrayList<>(allProducts.stream()
								.filter(p -> cr.equals(p.get("close_reason"))).toList());
					}
				}
			}

			int pageSize = 10;
			int totalCount = allProducts != null ? allProducts.size() : 0;
			int totalPages = (int) Math.ceil((double) totalCount / pageSize);
			if (page < 1) page = 1;
			if (page > totalPages && totalPages > 0) page = totalPages;
			int fromIndex = (page - 1) * pageSize;
			int toIndex = Math.min(fromIndex + pageSize, totalCount);
			List<Map<String, Object>> products = (allProducts != null && fromIndex < totalCount)
					? allProducts.subList(fromIndex, toIndex) : List.of();

			model.addAttribute("products", products);
			model.addAttribute("currentPage", page);
			model.addAttribute("totalPages", totalPages);
			model.addAttribute("totalCount", totalCount);

			model.addAttribute("categories", fetchCategories());
			model.addAttribute("regions", fetchRegions());
			model.addAttribute("counts", counts);
		} catch (Exception e) {
			model.addAttribute("products", List.of());
			model.addAttribute("categories", List.of());
			model.addAttribute("regions", List.of());
			model.addAttribute("counts", Map.of());
			model.addAttribute("currentPage", 1);
			model.addAttribute("totalPages", 0);
			model.addAttribute("totalCount", 0);
		}

		model.addAttribute("currentTab", currentTab);
		model.addAttribute("currentCategory", currentCategory);
		model.addAttribute("currentRegion", currentRegion);
		model.addAttribute("currentStatus", currentStatus);
		model.addAttribute("currentCloseReason", currentCloseReason);
		model.addAttribute("searchKeyword", searchKeyword);
		model.addAttribute("currentExpiringDays", currentExpiringDays);
		model.addAttribute("currentSort", sort);
		model.addAttribute("includeHidden", includeHidden);
		model.addAttribute("visibleOnly", visibleOnly);
		return "admin/product";
	}

	@GetMapping("/product-view")
	public String productView(@RequestParam("id") int id, Model model) {
		model.addAttribute("pageTitle", "상품 상세");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "상품리스트");
		try {
			Map<String, Object> product = wc
					.get()
					.uri("/products/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			if (product == null) return "redirect:/admin/product";
			model.addAttribute("p", product);
		} catch (WebClientResponseException.NotFound e) {
			return "redirect:/admin/product";
		} catch (Exception e) {
			return "redirect:/admin/product";
		}
		return "admin/product_view";
	}

	@GetMapping("/product-edit")
	public String productEdit(@RequestParam("id") int id, Model model) {
		model.addAttribute("pageTitle", "상품 수정");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "상품리스트");
		try {
			Map<String, Object> product = wc
					.get()
					.uri("/products/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			if (product == null) return "redirect:/admin/product";
			model.addAttribute("p", product);
			model.addAttribute("categories", fetchCategories());
			model.addAttribute("regions", fetchRegions());
		} catch (WebClientResponseException.NotFound e) {
			return "redirect:/admin/product";
		} catch (Exception e) {
			return "redirect:/admin/product";
		}
		return "admin/product_edit";
	}

	@PostMapping(value = "/product-edit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public String productEditSubmit(@RequestParam Map<String, String> params,
									@RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
									@RequestParam(value = "pdfFile", required = false) MultipartFile pdfFile) {
		String productId = params.get("productId");
		try {
			Map<String, String> body = new HashMap<>(params);

			if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
				String path = uploadFile(thumbnailFile);
				body.put("thumbnail", path);
			}
			if (pdfFile != null && !pdfFile.isEmpty()) {
				String path = uploadFile(pdfFile);
				body.put("pdfFile", path);
			}

			body.remove("thumbnailFile");
			body.remove("productId");
			body.remove("pdfFile");
			wc
					.put()
					.uri("/products/" + productId)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/product-view?id=" + productId;
	}

	@PostMapping(value = "/product-edit", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public ResponseEntity<Map<String, String>> productEditSubmitJson(@RequestBody Map<String, String> params) {
		String productId = params.get("productId");
		if (productId == null || productId.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("message", "상품 ID가 없습니다."));
		}
		try {
			Map<String, String> body = new HashMap<>(params);
			body.remove("productId");
			String departuresJson = body.remove("departuresJson");
			wc
					.put()
					.uri("/products/" + productId)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			String depError = saveDeparturesSafe(productId, departuresJson);
			var response = new HashMap<String, String>();
			response.put("result", "ok");
			response.put("redirectUrl", "/admin/product-view?id=" + productId);
			if (depError != null) response.put("departureWarning", depError);
			return ResponseEntity.ok(response);
		} catch (WebClientResponseException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("message", "상품 수정에 실패했습니다."));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("message", "상품 수정 중 오류가 발생했습니다."));
		}
	}

	@GetMapping("/product-new")
	public String productNew(Model model) {
		model.addAttribute("pageTitle", "상품 등록");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "상품리스트");
		try {
			model.addAttribute("categories", fetchCategories());
			model.addAttribute("regions", fetchRegions());
		} catch (Exception e) {
			model.addAttribute("categories", List.of());
			model.addAttribute("regions", List.of());
		}
		return "admin/product_new";
	}

	@PostMapping(value = "/product-new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public String productNewSubmit(@RequestParam Map<String, String> params,
								   @RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
								   @RequestParam(value = "pdfFile", required = false) MultipartFile pdfFile) {
		try {
			Map<String, String> body = new HashMap<>(params);

			if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
				String path = uploadFile(thumbnailFile);
				body.put("thumbnail", path);
			}
			if (pdfFile != null && !pdfFile.isEmpty()) {
				String path = uploadFile(pdfFile);
				body.put("pdfFile", path);
			}

			body.remove("thumbnailFile");
			body.remove("pdfFile");
			wc
					.post()
					.uri("/products")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "redirect:/admin/product";
	}

	@PostMapping(value = "/product-new", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public ResponseEntity<Map<String, String>> productNewSubmitJson(@RequestBody Map<String, String> params) {
		try {
			String departuresJson = params.remove("departuresJson");
			Map result = wc
					.post()
					.uri("/products")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(params)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			String depError = null;
			if (departuresJson != null && !departuresJson.isBlank() && result != null) {
				Object pid = result.get("product_id");
				if (pid != null) {
					depError = saveDeparturesSafe(pid.toString(), departuresJson);
				}
			}
			var response = new HashMap<String, String>();
			response.put("result", "ok");
			response.put("redirectUrl", "/admin/product");
			if (result != null && result.get("product_id") != null) {
				response.put("product_id", result.get("product_id").toString());
			}
			if (depError != null) response.put("departureWarning", depError);
			return ResponseEntity.ok(response);
		} catch (WebClientResponseException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("message", "상품 등록에 실패했습니다."));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("message", "상품 등록 중 오류가 발생했습니다."));
		}
	}

	@PostMapping(value = "/product-file-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseBody
	public ResponseEntity<Map<String, String>> productFileUpload(
			@RequestParam("file") MultipartFile file) {
		if (file.isEmpty()) {
			return ResponseEntity.badRequest().body(Map.of("message", "업로드할 파일이 없습니다."));
		}
		try {
			return ResponseEntity.ok(Map.of("path", uploadFile(file)));
		} catch (WebClientResponseException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("message", "파일 업로드에 실패했습니다."));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("message", "파일 업로드 중 오류가 발생했습니다."));
		}
	}

	// ===== 상품 이미지 관리 =====

	@PostMapping(value = "/product/{productId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseBody
	public ResponseEntity<Map<String, Object>> addProductImage(
			@PathVariable("productId") String productId,
			@RequestParam("file") MultipartFile file) {
		try {
			String path = uploadFile(file);
			Map<String, Object> result = wc
					.post()
					.uri("/products/" + productId + "/images")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(Map.of("imagePath", path))
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			return ResponseEntity.ok(result);
		} catch (WebClientResponseException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("error", e.getResponseBodyAsString()));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("error", "이미지 업로드 실패"));
		}
	}

	@DeleteMapping("/product/{productId}/images/{imageId}")
	@ResponseBody
	public ResponseEntity<Map<String, String>> deleteProductImage(
			@PathVariable("productId") String productId,
			@PathVariable("imageId") String imageId) {
		try {
			wc.delete()
					.uri("/products/" + productId + "/images/" + imageId)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return ResponseEntity.ok(Map.of("result", "삭제 완료"));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("error", "이미지 삭제 실패"));
		}
	}

	@PutMapping("/product/{productId}/images/reorder")
	@ResponseBody
	public ResponseEntity<Map<String, String>> reorderProductImages(
			@PathVariable("productId") String productId,
			@RequestBody List<Long> imageIds) {
		try {
			wc.put()
					.uri("/products/" + productId + "/images/reorder")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(imageIds)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return ResponseEntity.ok(Map.of("result", "순서 변경 완료"));
		} catch (Exception e) {
			return ResponseEntity.internalServerError()
					.body(Map.of("error", "순서 변경 실패"));
		}
	}

	@GetMapping("/product-departures")
	@ResponseBody
	public List<Map> productDepartures(@RequestParam("productId") String productId) {
		try {
			List<Map> result = wc
					.get()
					.uri("/products/" + productId + "/departures")
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map>>() {})
					.block();
			return result != null ? result : List.of();
		} catch (Exception e) {
			return List.of();
		}
	}

	private String saveDeparturesSafe(String productId, String departuresJson) {
		if (departuresJson == null || departuresJson.isBlank() || "[]".equals(departuresJson.trim())) return null;
		try {
			var objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
			List<Map<String, String>> departures = objectMapper.readValue(departuresJson,
					objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
			wc
					.put()
					.uri("/products/" + productId + "/departures")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(departures)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return null;
		} catch (Exception e) {
			System.err.println("출발일 저장 실패: " + e.getMessage());
			return "출발일정 저장에 실패했습니다: " + e.getMessage();
		}
	}

	@PatchMapping("/product-activate")
	@ResponseBody
	public Map<String, String> activateProduct(@RequestBody Map<String, String> body) {
		try {
			String id = body.get("id");
			Map result = wc
					.patch()
					.uri("/products/" + id + "/activate")
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			if (result != null && result.containsKey("newStatus")) {
				return Map.of("result", "ok", "newStatus", result.get("newStatus").toString());
			}
			return Map.of("result", "ok");
		} catch (Exception e) {
			String msg = e.getMessage();
			if (msg != null && msg.contains("판매 종료일")) {
				return Map.of("result", "error", "message", "판매 종료일이 이미 경과했습니다. 판매기간을 먼저 수정해주세요.");
			}
			return Map.of("result", "error", "message", msg != null ? msg : "활성화 실패");
		}
	}

	@PatchMapping("/product-status")
	@ResponseBody
	public Map<String, String> updateProductStatus(@RequestBody Map<String, String> body) {
		try {
			String id = body.get("id");
			Map<String, String> payload = new HashMap<>();
			payload.put("status", body.get("status"));
			if (body.containsKey("closeReason")) payload.put("closeReason", body.get("closeReason"));
			if (body.containsKey("closeMemo")) payload.put("closeMemo", body.get("closeMemo"));
			wc
					.patch()
					.uri("/products/" + id + "/status")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(payload)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@GetMapping("/expired-display-removed")
	@ResponseBody
	public Map<String, Object> expiredDisplayRemoved() {
		try {
			Map<String, Object> result = wc
					.get()
					.uri("/products/expired-display-removed")
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			return result != null ? result : Map.of("names", List.of());
		} catch (Exception e) {
			return Map.of("names", List.of());
		}
	}

	@PatchMapping("/product-visible")
	@ResponseBody
	public Map<String, String> updateProductVisible(@RequestBody Map<String, String> body) {
		try {
			String id = body.get("id");
			wc
					.patch()
					.uri("/products/" + id + "/visible")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(Map.of("visible", body.get("visible")))
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@PostMapping("/product-copy")
	@ResponseBody
	public Map<String, String> copyProduct(@RequestBody Map<String, String> body) {
		try {
			String id = body.get("id");
			wc
					.post()
					.uri("/products/" + id + "/copy")
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			return Map.of("result", "ok");
		} catch (Exception e) {
			return Map.of("result", "error", "message", e.getMessage());
		}
	}

	@GetMapping("/product-category")
	public String productCategory(Model model,
								  @RequestParam(value = "tab", required = false, defaultValue = "category") String tab) {
		model.addAttribute("pageTitle", "카테고리 및 지역구분");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리 및 지역구분");
		model.addAttribute("currentTab", tab);
		try {
			model.addAttribute("categories", fetchCategories());
			model.addAttribute("regions", fetchRegions());
		} catch (Exception e) {
			model.addAttribute("categories", List.of());
			model.addAttribute("regions", List.of());
		}
		return "admin/product_category";
	}

	@GetMapping("/product-category-new")
	public String productCategoryNew(Model model) {
		model.addAttribute("pageTitle", "카테고리 등록");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리 및 지역구분");
		return "admin/product_category_new";
	}

	@PostMapping("/product-category-new")
	public String productCategoryNewSubmit(@RequestParam("categoryCode") String categoryCode,
										   @RequestParam("categoryName") String categoryName,
										   @RequestParam("displayOrder") int displayOrder,
										   @RequestParam(value = "defaultAdultQty", defaultValue = "1") int defaultAdultQty,
										   @RequestParam(value = "lockAdultQtyYn", defaultValue = "N") String lockAdultQtyYn,
										   @RequestParam(value = "useChildYn", defaultValue = "Y") String useChildYn,
										   @RequestParam(value = "useInfantYn", defaultValue = "Y") String useInfantYn,
										   @RequestParam(value = "useDisabledYn", defaultValue = "N") String useDisabledYn,
										   @RequestParam(value = "bookingNotice", required = false) String bookingNotice,
										   RedirectAttributes ra) {
		try {
			var body = new java.util.HashMap<String, Object>();
			body.put("categoryCode", categoryCode);
			body.put("categoryName", categoryName);
			body.put("displayOrder", displayOrder);
			body.put("defaultAdultQty", defaultAdultQty);
			body.put("lockAdultQtyYn", lockAdultQtyYn);
			body.put("useChildYn", useChildYn);
			body.put("useInfantYn", useInfantYn);
			body.put("useDisabledYn", useDisabledYn);
			body.put("bookingNotice", bookingNotice != null && !bookingNotice.isBlank() ? bookingNotice : null);
			wc
					.post()
					.uri("/product-categories")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			ra.addFlashAttribute("successMessage", "카테고리를 등록했습니다.");
			return "redirect:/admin/product-category";
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "카테고리 등록에 실패했습니다.");
			return "redirect:/admin/product-category-new";
		}
	}

	@GetMapping("/product-category-edit")
	public String productCategoryEdit(@RequestParam("id") long id, Model model, RedirectAttributes ra) {
		model.addAttribute("pageTitle", "카테고리 수정");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리 및 지역구분");
		try {
			Map<String, Object> category = wc
					.get()
					.uri("/product-categories/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			model.addAttribute("categories", fetchCategories());
			model.addAttribute("category", category);
			return "admin/product_category_edit";
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "카테고리 정보를 불러오지 못했습니다.");
			return "redirect:/admin/product-category";
		}
	}

	@PostMapping("/product-category-edit")
	public String productCategoryEditSubmit(@RequestParam("categoryId") long categoryId,
											@RequestParam("categoryCode") String categoryCode,
											@RequestParam("categoryName") String categoryName,
											@RequestParam("displayOrder") int displayOrder,
											@RequestParam(value = "defaultAdultQty", defaultValue = "1") int defaultAdultQty,
											@RequestParam(value = "lockAdultQtyYn", defaultValue = "N") String lockAdultQtyYn,
											@RequestParam(value = "useChildYn", defaultValue = "Y") String useChildYn,
											@RequestParam(value = "useInfantYn", defaultValue = "Y") String useInfantYn,
											@RequestParam(value = "useDisabledYn", defaultValue = "N") String useDisabledYn,
											@RequestParam(value = "bookingNotice", required = false) String bookingNotice,
											RedirectAttributes ra) {
		try {
			var body = new java.util.HashMap<String, Object>();
			body.put("categoryCode", categoryCode);
			body.put("categoryName", categoryName);
			body.put("displayOrder", displayOrder);
			body.put("defaultAdultQty", defaultAdultQty);
			body.put("lockAdultQtyYn", lockAdultQtyYn);
			body.put("useChildYn", useChildYn);
			body.put("useInfantYn", useInfantYn);
			body.put("useDisabledYn", useDisabledYn);
			body.put("bookingNotice", bookingNotice != null && !bookingNotice.isBlank() ? bookingNotice : null);
			wc
					.put()
					.uri("/product-categories/" + categoryId)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(body)
					.retrieve()
					.bodyToMono(Map.class)
					.block();
			ra.addFlashAttribute("successMessage", "카테고리를 수정했습니다.");
			return "redirect:/admin/product-category";
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "카테고리 수정에 실패했습니다.");
			return "redirect:/admin/product-category-edit?id=" + categoryId;
		}
	}

	@PostMapping("/product-category-delete")
	public String productCategoryDelete(@RequestParam("id") long id, RedirectAttributes ra) {
		try {
			wc
					.delete()
					.uri("/product-categories/" + id)
					.retrieve()
					.toBodilessEntity()
					.block();
			ra.addFlashAttribute("successMessage", "카테고리를 삭제했습니다.");
		} catch (WebClientResponseException e) {
			if (e.getStatusCode().value() == 409) {
				ra.addFlashAttribute("errorMessage", "등록된 상품이 있는 카테고리는 삭제할 수 없습니다.");
			} else {
				ra.addFlashAttribute("errorMessage", "카테고리 삭제에 실패했습니다.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "카테고리 삭제에 실패했습니다.");
		}
		return "redirect:/admin/product-category";
	}

	@GetMapping("/product-region-new")
	public String productRegionNew(Model model) {
		model.addAttribute("pageTitle", "지역구분 등록");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리 및 지역구분");
		return "admin/product_region_new";
	}

	@GetMapping("/product-region-edit")
	public String productRegionEdit(@RequestParam("id") long id, Model model, RedirectAttributes ra) {
		model.addAttribute("pageTitle", "지역구분 수정");
		model.addAttribute("menuGroup", "상품관리");
		model.addAttribute("currentMenu", "카테고리 및 지역구분");
		try {
			Map<String, Object> region = wc
					.get()
					.uri("/product-regions/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			model.addAttribute("regions", fetchRegions());
			model.addAttribute("region", region);
			return "admin/product_region_edit";
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "지역구분 정보를 불러오지 못했습니다.");
			return "redirect:/admin/product-category?tab=region";
		}
	}

	// ===== 지역 CRUD =====
	@PostMapping("/product-region-new")
	public String productRegionNewSubmit(@RequestParam("regionCode") String regionCode,
										 @RequestParam("regionName") String regionName,
										 @RequestParam("displayOrder") int displayOrder,
										 RedirectAttributes ra) {
		try {
			wc.post().uri("/product-regions")
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(Map.of("regionCode", regionCode, "regionName", regionName, "displayOrder", String.valueOf(displayOrder)))
					.retrieve().bodyToMono(Map.class).block();
			ra.addFlashAttribute("successMessage", "지역구분을 등록했습니다.");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "지역구분 등록에 실패했습니다.");
		}
		return "redirect:/admin/product-category?tab=region";
	}

	@PostMapping("/product-region-edit")
	public String productRegionEditSubmit(@RequestParam("regionId") long regionId,
										  @RequestParam("regionCode") String regionCode,
										  @RequestParam("regionName") String regionName,
										  @RequestParam("displayOrder") int displayOrder,
										  RedirectAttributes ra) {
		try {
			wc.put().uri("/product-regions/" + regionId)
					.contentType(MediaType.APPLICATION_JSON)
					.bodyValue(Map.of("regionCode", regionCode, "regionName", regionName, "displayOrder", String.valueOf(displayOrder)))
					.retrieve().bodyToMono(Map.class).block();
			ra.addFlashAttribute("successMessage", "지역구분을 수정했습니다.");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "지역구분 수정에 실패했습니다.");
		}
		return "redirect:/admin/product-category?tab=region";
	}

	@PostMapping("/product-region-delete")
	public String productRegionDelete(@RequestParam("id") long id, RedirectAttributes ra) {
		try {
			wc.delete().uri("/product-regions/" + id)
					.retrieve().toBodilessEntity().block();
			ra.addFlashAttribute("successMessage", "지역구분을 삭제했습니다.");
		} catch (WebClientResponseException e) {
			if (e.getStatusCode().value() == 409) {
				ra.addFlashAttribute("errorMessage", "등록된 상품이 있는 지역구분은 삭제할 수 없습니다.");
			} else {
				ra.addFlashAttribute("errorMessage", "지역구분 삭제에 실패했습니다.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "지역구분 삭제에 실패했습니다.");
		}
		return "redirect:/admin/product-category?tab=region";
	}

	private String uploadFile(MultipartFile file) {
		try {
			MultipartBodyBuilder builder = new MultipartBodyBuilder();
			builder.part("file", new ByteArrayResource(file.getBytes()) {
				@Override
				public String getFilename() {
					return file.getOriginalFilename();
				}
			});
			Map<String, String> result = wc
					.post()
					.uri("/files/upload")
					.contentType(MediaType.MULTIPART_FORM_DATA)
					.bodyValue(builder.build())
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
					.block();
			return result != null ? result.get("path") : null;
		} catch (Exception e) {
			throw new RuntimeException("파일 업로드 실패", e);
		}
	}

	private List<Map<String, Object>> fetchCategories() {
		List<Map<String, Object>> categories = wc
				.get()
				.uri("/product-categories")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
		return categories != null ? categories : List.of();
	}

	private List<Map<String, Object>> fetchRegions() {
		List<Map<String, Object>> regions = wc
				.get()
				.uri("/product-regions")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
				.block();
		return regions != null ? regions : List.of();
	}

	private Map<String, Object> fetchProductCounts() {
		Map<String, Object> counts = wc
				.get()
				.uri("/products/count")
				.retrieve()
				.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
				.block();
		return counts != null ? counts : Map.of();
	}

	private URI buildProductListUri(String category, String region, String status, String keyword,
								   Integer expiringDays, boolean includeHidden, String sort, String visibleOnly,
								   String closeReason) {
		UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiUrl).path("/products");
		if (category != null) builder.queryParam("category", category);
		if (region != null) builder.queryParam("region", region);
		if (status != null) builder.queryParam("status", status);
		if (closeReason != null) builder.queryParam("closeReason", closeReason);
		if (keyword != null) builder.queryParam("keyword", keyword);
		if (expiringDays != null) builder.queryParam("expiringDays", expiringDays);
		if (includeHidden) builder.queryParam("includeHidden", true);
		if ("hidden".equals(visibleOnly)) builder.queryParam("visibleOnly", "hidden");
		if (sort != null && !"latest".equals(sort)) builder.queryParam("sort", sort);
		return builder.build().encode().toUri();
	}

	private String normalize(String value) {
		if (value == null) return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private Integer normalizeExpiringDays(Integer expiringDays) {
		if (expiringDays == null) return 15;
		if (expiringDays == 15 || expiringDays == 30 || expiringDays == 60) {
			return expiringDays;
		}
		return 15;
	}

	private String normalizeCloseReason(String closeReason) {
		String normalized = normalize(closeReason);
		if (normalized == null || "ALL".equalsIgnoreCase(normalized)) {
			return null;
		}
		if ("기간만료".equals(normalized) || "완판".equals(normalized) || "기타".equals(normalized)) {
			return normalized;
		}
		if ("수동마감".equals(normalized)) {
			return "기타";
		}
		return null;
	}

	private long countExpiring(List<Map<String, Object>> products, java.time.LocalDate today, int days) {
		java.time.LocalDate limit = today.plusDays(days);
		return products.stream()
				.filter(p -> "판매중".equals(p.get("status"))
						&& "Y".equals(p.get("visible"))
						&& p.get("sale_end_date") != null
						&& isDateWithin(p.get("sale_end_date"), today, limit))
				.count();
	}

	private boolean isDateWithin(Object dateObj, java.time.LocalDate from, java.time.LocalDate to) {
		try {
			java.time.LocalDate d = java.time.LocalDate.parse(dateObj.toString().substring(0, 10));
			return !d.isBefore(from) && !d.isAfter(to);
		} catch (Exception e) {
			return false;
		}
	}
}
