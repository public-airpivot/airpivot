package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserHotelController {

	@GetMapping({"/user/hotel", "/user/hotel/search", "/user/hotel/booking", "/user/hotel/complete", "/user/hotel/lookup"})
	public String userHotel() {
		return "user/hotel_app";
	}

	@GetMapping("/user/hotel/booking/{bookingNo}")
	public String userHotelBookingDetail() {
		return "user/hotel_app";
	}

	@GetMapping("/user/hotel/detail/{code}")
	public String userHotelDetail() {
		return "user/hotel_app";
	}
}
