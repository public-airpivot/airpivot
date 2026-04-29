package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class CsController {
	
	@GetMapping("/cs")
    public String cs(Model model) {
        return "user/cs";
    }
}
