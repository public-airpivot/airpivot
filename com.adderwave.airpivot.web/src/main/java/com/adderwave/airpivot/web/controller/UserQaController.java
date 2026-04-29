package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class UserQaController {

	@GetMapping("/qa")
	public String qa() {
		return "user/qa";
	}
	
	@GetMapping("/qa-view")
	public String qaview() {
		return "user/qa_view";
	}
	
	@GetMapping("/qa-write")
	public String qawrite() {
		return "user/qa_write";
	}
}
