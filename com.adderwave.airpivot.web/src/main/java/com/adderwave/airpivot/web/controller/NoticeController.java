package com.adderwave.airpivot.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("/user")
public class NoticeController {

    @Value("${api.user-url}")
    private String apiUrl;

    @Value("${cdn.base-url:}")
    private String cdnUrl;

    @GetMapping("/notice")
    public String notice(Model m,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "searchType", defaultValue = "") String searchType,
            @RequestParam(name = "searchKeyword", defaultValue = "") String searchKeyword) {

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/notices?page=" + page
                + "&searchType=" + searchType
                + "&searchKeyword=" + searchKeyword;

        try {
            Map<String, Object> response = restTemplate.getForObject(requestUrl, Map.class);

            if (response != null) {
                int totalPages = parseInt(response.get("totalPages"), 0);
                int currentPage = parseInt(response.get("currentPage"), 1);
                int totalCount = parseInt(response.get("totalCount"), 0);
                int limit = parseInt(response.get("limit"), 10);

                int pageBlock = 5;   // 1~5, 6~10, 11~15
                int startPage = ((currentPage - 1) / pageBlock) * pageBlock + 1;
                int endPage = Math.min(startPage + pageBlock - 1, totalPages);

                m.addAttribute("list", response.get("list"));
                m.addAttribute("totalPages", totalPages);
                m.addAttribute("currentPage", currentPage);
                m.addAttribute("totalCount", totalCount);
                m.addAttribute("limit", limit);

                m.addAttribute("startPage", startPage);
                m.addAttribute("endPage", endPage);
                m.addAttribute("pageBlock", pageBlock);
            }
        } catch (Exception e) {
            System.out.println("user notice 파트 로드 실패 : " + e.getMessage());

            m.addAttribute("list", null);
            m.addAttribute("totalPages", 0);
            m.addAttribute("currentPage", 1);
            m.addAttribute("totalCount", 0);
            m.addAttribute("limit", 10);
            m.addAttribute("startPage", 1);
            m.addAttribute("endPage", 1);
            m.addAttribute("pageBlock", 5);
        }

        m.addAttribute("searchType", searchType);
        m.addAttribute("searchKeyword", searchKeyword);

        return "user/notice";
    }

    @GetMapping("/notice-view/{id}")
    public String noticeView(@PathVariable(name = "id") int id, Model m) {
        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/notices/" + id;

        try {
            Map<String, Object> notice = restTemplate.getForObject(requestUrl, Map.class);
            if (notice == null || notice.isEmpty()) {
                throw new RuntimeException("데이터가 없습니다.");
            }
            m.addAttribute("notice", notice);
            m.addAttribute("cdnUrl", cdnUrl);
        } catch (Exception e) {
            System.err.println("상세 로드 실패: " + e.getMessage());
            return "redirect:/user/notice";
        }

        return "user/notice_view";
    }

    private int parseInt(Object value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}