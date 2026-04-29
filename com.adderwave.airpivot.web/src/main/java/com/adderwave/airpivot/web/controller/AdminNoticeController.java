package com.adderwave.airpivot.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminNoticeController {

    @Value("${api.user-url}")
    private String apiUrl;

    // 리스트 페이지 띄우기
    @GetMapping("/notice")
    public String notice(Model m,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "searchType", defaultValue = "") String searchType,
            @RequestParam(name = "searchKeyword", defaultValue = "") String searchKeyword) {

        m.addAttribute("pageTitle", "공지사항 관리");

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/notices?page=" + page
                + "&searchType=" + searchType
                + "&searchKeyword=" + searchKeyword;

        try {
            Map<String, Object> response = restTemplate.getForObject(requestUrl, Map.class);

            if (response != null) {
                int totalPages = parseInt(response.get("totalPages"), 0);
                int currentPage = parseInt(response.get("currentPage"), 1);

                int pageBlock = 5; // 1~5, 6~10, 11~15
                int startPage = ((currentPage - 1) / pageBlock) * pageBlock + 1;
                int endPage = Math.min(startPage + pageBlock - 1, totalPages);

                m.addAttribute("list", response.get("list"));
                m.addAttribute("totalPages", totalPages);
                m.addAttribute("currentPage", currentPage);
                m.addAttribute("totalCount", parseInt(response.get("totalCount"), 0));
                m.addAttribute("limit", parseInt(response.get("limit"), 10));

                m.addAttribute("startPage", startPage);
                m.addAttribute("endPage", endPage);
                m.addAttribute("pageBlock", pageBlock);
            }
        } catch (Exception e) {
            System.err.println("공지사항 로드 실패: " + e.getMessage());
            m.addAttribute("totalPages", 0);
            m.addAttribute("currentPage", 1);
            m.addAttribute("totalCount", 0);
            m.addAttribute("limit", 10);
            m.addAttribute("startPage", 1);
            m.addAttribute("endPage", 1);
        }

        m.addAttribute("searchType", searchType);
        m.addAttribute("searchKeyword", searchKeyword);

        return "admin/notice";
    }

    private int parseInt(Object value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    // 작성 페이지 띄우기
    @GetMapping("/notice-write")
    public String notice_write(Model m) {
        m.addAttribute("pageTitle", "공지사항 작성");
        return "admin/notice_write";
    }

    // 수정 페이지 띄우기
    @GetMapping("/notice-edit/{id}")
    public String notice_edit(@PathVariable(name = "id") int id, Model m) {
        m.addAttribute("pageTitle", "공지사항 수정");

        RestTemplate restTemplate = new RestTemplate();
        String requestUrl = apiUrl + "/notices/" + id;

        try {
            Map<String, Object> notice = restTemplate.getForObject(requestUrl, Map.class);

            if (notice == null || notice.isEmpty()) {
                throw new RuntimeException("API에서 빈 데이터를 반환했습니다.");
            }

            m.addAttribute("notice", notice);
        } catch (Exception e) {
            System.err.println("상세 데이터 로드 실패: " + e.getMessage());
        }

        return "admin/notice_edit";
    }

    // 수정 폼 처리하기
    @PostMapping("/notice-edit/{id}")
    public String notice_update(
            @PathVariable(name = "id") int id,
            @RequestParam(name = "title") String title,
            @RequestParam(name = "author") String author,
            @RequestParam(name = "content") String content,
            @RequestParam(name = "attachment", required = false) MultipartFile file,
            RedirectAttributes ra) {

        try {
            RestTemplate restTemplate = new RestTemplate();
            String requestUrl = apiUrl + "/notices/" + id;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("title", title);
            body.add("author", author);
            body.add("content", content);

            if (file != null && !file.isEmpty()) {
                body.add("file", file.getResource());
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            restTemplate.exchange(requestUrl, HttpMethod.PUT, requestEntity, String.class);

            ra.addFlashAttribute("msg", "공지사항이 성공적으로 수정되었습니다.");
        } catch (Exception e) {
            System.err.println("수정 통신 실패: " + e.getMessage());
        }

        return "redirect:/admin/notice";
    }
    
    
    @PostMapping("/notice-delete/{id}")
    public String notice_delete(
            @PathVariable(name = "id") int id,
            RedirectAttributes ra) {

        try {
            RestTemplate restTemplate = new RestTemplate();
            String requestUrl = apiUrl + "/notices/" + id;

            restTemplate.exchange(requestUrl, HttpMethod.DELETE, HttpEntity.EMPTY, String.class);
            ra.addFlashAttribute("msg", "공지사항이 삭제되었습니다.");
        } catch (Exception e) {
            System.err.println("삭제 통신 실패: " + e.getMessage());
            ra.addFlashAttribute("msg", "공지사항 삭제 중 오류가 발생했습니다.");
        }

        return "redirect:/admin/notice";
    }
}