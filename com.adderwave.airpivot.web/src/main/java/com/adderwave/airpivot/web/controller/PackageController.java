package com.adderwave.airpivot.web.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user")
public class PackageController {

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

    private static final int PAGE_SIZE = 20;

    @GetMapping("/package")
    public String packagePage(Model model,
                              @RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "region", required = false) String region,
                              @RequestParam(value = "sort", required = false, defaultValue = "recommend") String sort,
                              @RequestParam(value = "departure", required = false) String departure,
                              @RequestParam(value = "page", required = false, defaultValue = "1") int page) {
        try {
            List<Map<String, Object>> categories = fetchCategories();
            model.addAttribute("categories", categories);

            if ((category == null || category.isBlank()) && !categories.isEmpty()) {
                String firstCategory = (String) categories.get(0).get("category_name");
                return "redirect:/user/package?category=" + java.net.URLEncoder.encode(firstCategory, java.nio.charset.StandardCharsets.UTF_8);
            }

            model.addAttribute("regions", fetchRegions());

            List<Map<String, Object>> allProducts = fetchProducts(category, region, sort, departure);
            int totalCount = allProducts.size();
            int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
            if (page < 1) page = 1;
            if (page > totalPages && totalPages > 0) page = totalPages;
            int fromIndex = (page - 1) * PAGE_SIZE;
            int toIndex = Math.min(fromIndex + PAGE_SIZE, totalCount);
            List<Map<String, Object>> products = (fromIndex < totalCount)
                    ? allProducts.subList(fromIndex, toIndex) : List.of();

            model.addAttribute("products", products);
            model.addAttribute("totalCount", totalCount);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", totalPages);
        } catch (Exception e) {
            model.addAttribute("categories", List.of());
            model.addAttribute("regions", List.of());
            model.addAttribute("products", List.of());
            model.addAttribute("totalCount", 0);
            model.addAttribute("currentPage", 1);
            model.addAttribute("totalPages", 0);
        }
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentRegion", region);
        model.addAttribute("currentSort", sort);
        model.addAttribute("currentDeparture", departure);
        return "user/package";
    }

    @GetMapping("/package-view")
    public String packageView(@RequestParam("id") int id, Model model) {
        try {
            Map<String, Object> product = wc
                    .get().uri("/products/" + id)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            model.addAttribute("p", product);
            
            // 리뷰 조회
            List<Map<String, Object>> rlist = WebClient.create(apiUrl)
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/review")
                            .queryParam("productId", id)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                    .block();
            model.addAttribute("rlist", rlist);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "user/package_view";
    }

    private List<Map<String, Object>> fetchRegions() {
        List<Map<String, Object>> result = wc
                .get().uri("/product-regions")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
        return result != null ? result : List.of();
    }

    private List<Map<String, Object>> fetchCategories() {
        List<Map<String, Object>> result = wc
                .get().uri("/product-categories")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
        return result != null ? result : List.of();
    }

    private List<Map<String, Object>> fetchProducts(String category, String region, String sort, String departure) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiUrl).path("/products")
                .queryParam("visibleOnly", "user");
        if (category != null && !category.isBlank()) {
            builder.queryParam("category", category);
        }
        if (region != null && !region.isBlank()) {
            builder.queryParam("region", region);
        }
        if (departure != null && !departure.isBlank()) {
            builder.queryParam("departure", departure);
        }
        if (sort != null && !sort.isBlank()) {
            builder.queryParam("sort", sort);
        }
        URI uri = builder.build().encode().toUri();
        List<Map<String, Object>> result = wc
                .get().uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
        return result != null ? result : List.of();
    }
}
