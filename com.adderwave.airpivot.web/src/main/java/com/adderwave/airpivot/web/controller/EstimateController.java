package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class EstimateController {

	
	@GetMapping("/estimate")
	public String estimate(HttpSession session){
		if(session.getAttribute("loginMember") == null) {
			return "redirect:/user/login";
		}
		return "user/estimate";
	}
	
}
