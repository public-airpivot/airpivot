package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin/flight-routes")
public class AdminRouteController {

    private final WebClient webClient = WebClient.create("http://localhost:14580");

    // 1. 노선 관리 페이지 렌더링
    @GetMapping
    public String routeManagePage(Model model) {
    	model.addAttribute("pageTitle", "항공노선관리");
        try {
            RouteMasterDto[] response = webClient.get()
                    .uri("/flight-routes")
                    .retrieve()
                    .bodyToMono(RouteMasterDto[].class)
                    .block();
            
            List<RouteMasterDto> routes = response != null ? Arrays.asList(response) : Collections.emptyList();
            model.addAttribute("routes", routes);
        } catch (Exception e) {
            model.addAttribute("routes", Collections.emptyList());
            model.addAttribute("errorMessage", "API 서버 통신 오류: " + e.getMessage());
        }

        return "admin/flight-routes";
    }

    // 2. 소요 시간 수정 요청 처리
    @PostMapping("/duration")
    public String updateDuration(
            @RequestParam("dep") String dep,
            @RequestParam("arr") String arr,
            @RequestParam("duration") Integer duration,
            RedirectAttributes redirectAttributes) {
        
        try {
            webClient.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/flight-routes/duration")
                            .queryParam("dep", dep)
                            .queryParam("arr", arr)
                            .queryParam("duration", duration)
                            .build())
                    .retrieve()
                    .bodyToMono(RouteMasterDto.class)
                    .block();

            redirectAttributes.addFlashAttribute("message", dep + " -> " + arr + " 노선의 소요 시간이 " + duration + "분으로 수정되었습니다.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "수정 실패: " + e.getMessage());
        }

        return "redirect:/admin/flight-routes";
    }
}