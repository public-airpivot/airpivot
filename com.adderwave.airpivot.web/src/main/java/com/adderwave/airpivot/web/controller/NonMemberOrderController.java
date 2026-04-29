package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user") 
public class NonMemberOrderController {

	@GetMapping("/nonmemberorder")
    public String nonmemberordercontroller() {
       
        return "user/non_member_order";
    }
	
	@GetMapping("/order")
	public String ordercontroller() {
		
		return "user/order";
	}
}
