package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Controller
public class BannerController {

    @Value("${api.user-url}")
    private String userApiUrl;

    @GetMapping("/admin/banner/detail")
    public String Banner(Model model) {
    	model.addAttribute("pageTitle", "MAIN배너 수정");
        return "admin/banner";
    }

    @GetMapping("/admin/banner-new")
    public String Bannernew(Model model) {
    	model.addAttribute("pageTitle", "MAIN배너 등록");
    	return "admin/banner_new";
    }

    @GetMapping("/admin/ad-banner")
    public String adBanner(Model model) {
    	model.addAttribute("pageTitle", "AD배너관리");
        return "admin/ad_banner";
    }

    @GetMapping("/admin/fl-banner")
    public String flBanner(Model model) {
    	model.addAttribute("pageTitle", "FL배너관리");
        return "admin/fl_banner";
    }

    @GetMapping("/admin/hero")
    public String hero(Model model) {
    	model.addAttribute("pageTitle", "메인 히어로 관리");
    	model.addAttribute("currentMenu", "홈페이지관리");
    	try {
    		List<Map<String, Object>> heroList = WebClient.create(userApiUrl)
    				.get().uri("/banner/hero")
    				.retrieve()
    				.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
    				.block();
    		// Jackson 이 BSIZE_L / BFOCUS_X 같은 대문자 필드를 bsize_L / bfocus_X mixed case 로 내려주는 경우 대응.
    		// admin/hero 페이지의 window.__HERO_DATA__ 에서 소문자 키로 일관되게 접근할 수 있도록 여기서 정규화.
    		List<Map<String, Object>> normalized = new java.util.ArrayList<>();
    		if (heroList != null) {
    			for (Map<String, Object> raw : heroList) {
    				Map<String, Object> row = new java.util.LinkedHashMap<>();
    				for (Map.Entry<String, Object> e : raw.entrySet()) {
    					row.put(e.getKey().toLowerCase(), e.getValue());
    				}
    				normalized.add(row);
    			}
    		}
    		model.addAttribute("heroList", normalized);
    	} catch (Exception e) {
    		model.addAttribute("heroList", List.of());
    	}
    	return "admin/hero";
    }

    // 히어로 슬롯 저장 프록시 (관리자 JS fetch → user 모듈 /banner/hero)
    @PostMapping("/admin/hero/save")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> heroSave(
    		@RequestParam("tab") String tab,
    		@RequestParam("layer") String layer,
    		@RequestParam(value = "focusX", required = false) String focusX,
    		@RequestParam(value = "focusY", required = false) String focusY,
    		@RequestParam(value = "rotate", required = false) String rotate,
    		@RequestParam(value = "darken", required = false) String darken,
    		@RequestParam(value = "sizeL", required = false) String sizeL,
    		@RequestParam(value = "sizeS", required = false) String sizeS,
    		@RequestParam(value = "posX", required = false) String posX,
    		@RequestParam(value = "posY", required = false) String posY,
    		@RequestParam(value = "bsmall", required = false) String bsmall,
    		@RequestParam(value = "blarge", required = false) String blarge,
    		@RequestParam(value = "file", required = false) MultipartFile file) {
    	try {
    		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
    		form.add("BTAB", tab);
    		form.add("BLAYER", layer);
    		if (focusX != null) form.add("BFOCUS_X", focusX);
    		if (focusY != null) form.add("BFOCUS_Y", focusY);
    		if (rotate != null) form.add("BROTATE", rotate);
    		if (darken != null) form.add("BDARKEN", darken);
    		if (sizeL != null) form.add("BSIZE_L", sizeL);
    		if (sizeS != null) form.add("BSIZE_S", sizeS);
    		if (posX != null) form.add("BPOSX", posX);
    		if (posY != null) form.add("BPOSY", posY);
    		if (bsmall != null) form.add("BSMALL", bsmall);
    		if (blarge != null) form.add("BLARGE", blarge);
    		if (file != null && !file.isEmpty()) {
    			form.add("file", file.getResource());
    		}

    		@SuppressWarnings("unchecked")
    		Map<String, Object> resp = WebClient.create(userApiUrl)
    				.post().uri("/banner/hero")
    				.contentType(MediaType.MULTIPART_FORM_DATA)
    				.body(BodyInserters.fromMultipartData(form))
    				.retrieve()
    				.bodyToMono(Map.class)
    				.block();
    		return ResponseEntity.ok(resp != null ? resp : Map.of("result", "saved"));
    	} catch (Exception e) {
    		return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
    	}
    }

    // 히어로 슬롯 초기화 프록시 (관리자 JS fetch → user 모듈 /banner/hero/reset)
    @PostMapping("/admin/hero/reset")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> heroReset(
            @RequestParam("tab") String tab,
            @RequestParam("layer") String layer) {
        try {
            org.springframework.util.MultiValueMap<String, String> form = new org.springframework.util.LinkedMultiValueMap<>();
            form.add("tab", tab);
            form.add("layer", layer);

            @SuppressWarnings("unchecked")
            Map<String, Object> resp = WebClient.create(userApiUrl)
                    .post().uri("/banner/hero/reset")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(form))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return ResponseEntity.ok(resp != null ? resp : Map.of("result", "reset"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
