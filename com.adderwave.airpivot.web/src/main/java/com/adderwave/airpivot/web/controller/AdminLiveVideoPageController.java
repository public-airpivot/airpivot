package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/live-videos")
public class AdminLiveVideoPageController {

    @Value("${api.user-url}")
    private String userApiUrl;

    @GetMapping
    public String listPage(Model model) {
        model.addAttribute("userApiUrl", userApiUrl);
        model.addAttribute("pageTitle", "메인 페이지 광고 관리");
        return "admin/live_video_list";
    }

    @GetMapping("/new")
    public String newPage(Model model) {
        model.addAttribute("userApiUrl", userApiUrl);
        model.addAttribute("mode", "create");
        return "admin/live_video_form";
    }

    @GetMapping("/{liveVideoId}/edit")
    public String editPage(@PathVariable("liveVideoId") Long liveVideoId, Model model) {
        model.addAttribute("userApiUrl", userApiUrl);
        model.addAttribute("mode", "edit");
        model.addAttribute("liveVideoId", liveVideoId);
        return "admin/live_video_form";
    }
}