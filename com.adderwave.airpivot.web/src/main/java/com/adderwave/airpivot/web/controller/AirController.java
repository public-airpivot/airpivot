package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AirController {

    @GetMapping("/air")
    public String air(Model m) {
    	m.addAttribute("pageTitle", "비행노선관리");
        return "admin/air";
    }
}