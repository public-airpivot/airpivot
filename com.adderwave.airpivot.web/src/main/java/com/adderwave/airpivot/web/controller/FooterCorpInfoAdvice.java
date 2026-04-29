package com.adderwave.airpivot.web.controller;

import java.util.Collections;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.client.RestTemplate;

@ControllerAdvice
public class FooterCorpInfoAdvice {

    @Value("${api.user-url}")
    private String apiUrl;

    @ModelAttribute
    public void addFooterCorpInfo(Model model) {
        if (model.containsAttribute("footerCorp")) {
            return;
        }

        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> corpData = restTemplate.getForObject(apiUrl + "/corp-info", Map.class);

            if (corpData != null) {
                model.addAttribute("footerCorp", corpData);
            } else {
                model.addAttribute("footerCorp", Collections.emptyMap());
            }
        } catch (Exception e) {
            System.err.println("footer 기업정보 로드 실패: " + e.getMessage());
            model.addAttribute("footerCorp", Collections.emptyMap());
        }
    }
}