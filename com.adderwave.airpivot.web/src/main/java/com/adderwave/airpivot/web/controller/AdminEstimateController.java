package com.adderwave.airpivot.web.controller;

import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/admin")
public class AdminEstimateController {

    @Value("${api.user-url}")
    private String apiUrl;

    @GetMapping("/estimate/list")
    public String estimateList(
            Model m,
            @RequestParam(name = "type", defaultValue = "") String type,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page) {

        m.addAttribute("pageTitle", "견적관리");

        RestTemplate restTemplate = new RestTemplate();

        URI requestUri = UriComponentsBuilder
                .fromHttpUrl(apiUrl)
                .path("/admin/estimate/list")
                .queryParam("type", type)
                .queryParam("keyword", keyword)
                .queryParam("page", page)
                .queryParam("size", 10)
                .build()
                .encode()
                .toUri();

        try {
            Map<String, Object> response = restTemplate.getForObject(requestUri, Map.class);
            if (response != null) {
                m.addAllAttributes(response);
            }
        } catch (Exception e) {
            System.err.println("견적 목록 로드 실패: " + e.getMessage());
            m.addAttribute("list", Collections.emptyList());
            m.addAttribute("totalCount", 0);
            m.addAttribute("currentPage", 1);
            m.addAttribute("startPage", 1);
            m.addAttribute("endPage", 1);
            m.addAttribute("hasPrev", false);
            m.addAttribute("hasNext", false);
        }

        m.addAttribute("type", type);
        m.addAttribute("keyword", keyword);

        return "admin/estimate";
    }

    @GetMapping("/estimate/view/{no}")
    public String estimateView(
            @PathVariable(name = "no") Long no,
            Model m,
            RedirectAttributes ra) {

        m.addAttribute("pageTitle", "견적 상세조회");

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/admin/estimate/" + no;

        try {
            Map<String, Object> est = restTemplate.getForObject(requestUrl, Map.class);

            if (est == null || est.isEmpty()) {
                throw new RuntimeException("해당 견적 데이터가 존재하지 않습니다.");
            }

            m.addAttribute("est", est);
            return "admin/estimate_view";

        } catch (Exception e) {
            System.err.println("견적 상세 데이터 로드 실패: " + e.getMessage());
            ra.addFlashAttribute("errorMessage", "데이터를 불러올 수 없습니다.");
            return "redirect:/admin/estimate/list";
        }
    }

    @PostMapping("/estimate/update/{no}")
    public String updateEstimate(
            @PathVariable(name = "no") Long no,
            @RequestParam(name = "status") String status,
            @RequestParam(name = "adminMemo", required = false) String adminMemo,
            RedirectAttributes ra) {

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/admin/estimate/" + no + "/update";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("estimateNo", no);
        requestBody.put("status", status);
        requestBody.put("adminMemo", adminMemo);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    requestUrl,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody),
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                ra.addFlashAttribute("successMessage", "견적 요청 정보가 저장되었습니다.");
            } else {
                ra.addFlashAttribute("errorMessage", "견적 요청 저장에 실패했습니다.");
            }
        } catch (Exception e) {
            System.err.println("견적 수정 실패: " + e.getMessage());
            ra.addFlashAttribute("errorMessage", "견적 요청 저장 중 오류가 발생했습니다.");
        }

        return "redirect:/admin/estimate/view/" + no;
    }

    @PostMapping("/estimate/delete/{no}")
    public String deleteEstimate(
            @PathVariable(name = "no") Long no,
            RedirectAttributes ra) {

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/admin/estimate/" + no + "/delete";

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    requestUrl,
                    HttpMethod.POST,
                    HttpEntity.EMPTY,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                ra.addFlashAttribute("successMessage", "견적 요청이 삭제되었습니다.");
            } else {
                ra.addFlashAttribute("errorMessage", "견적 삭제에 실패했습니다.");
            }
        } catch (Exception e) {
            System.err.println("견적 삭제 실패: " + e.getMessage());
            ra.addFlashAttribute("errorMessage", "견적 삭제 중 오류가 발생했습니다.");
        }

        return "redirect:/admin/estimate/list";
    }
}