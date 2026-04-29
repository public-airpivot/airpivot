package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminReservationController {
	
	@GetMapping("/reservation")
    public String reservation(Model m) {
    	m.addAttribute("pageTitle", "예약관리");
        return "admin/reservation";
    }
	
	
	@GetMapping("/reservation-view")
    public String reservation_view(Model m) {
    	m.addAttribute("pageTitle", "예약 상세내역");
        return "admin/reservation_view";
    }
}






    