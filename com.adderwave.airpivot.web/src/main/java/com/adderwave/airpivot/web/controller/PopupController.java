package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/popup")
public class PopupController {

    @GetMapping
    public String popup(Model model) {
        model.addAttribute("pageTitle", "팝업관리");
        model.addAttribute("menuGroup", "홈페이지관리");
        model.addAttribute("currentMenu", "팝업관리");
        return "admin/popup";
    }
}