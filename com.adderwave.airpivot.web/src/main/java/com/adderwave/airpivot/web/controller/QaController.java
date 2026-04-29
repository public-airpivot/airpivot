package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class QaController {
	
	@Value("${api.user-url}")
	private String userApiUrl;
	
	@GetMapping("/admin/qa")
	public String qa(Model model) {
		model.addAttribute("pageTitle", "1:1 문의관리");
		return "admin/qa";
	}

	@GetMapping("/admin/qa-answer")
	public String qaAnswer(Model model) {
		model.addAttribute("pageTitle", "1:1 문의관리");
		return "admin/qa_answer";
		
	}
	
	
}
