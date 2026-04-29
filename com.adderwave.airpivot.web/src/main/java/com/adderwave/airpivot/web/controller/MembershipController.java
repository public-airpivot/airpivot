package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class MembershipController {

	@GetMapping("/membership")
	public String membership(){
		
		return "user/membership";
	}
	
}
