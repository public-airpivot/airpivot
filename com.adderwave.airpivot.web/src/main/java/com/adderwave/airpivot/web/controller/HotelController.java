package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class HotelController {

	@GetMapping("/hotel")
	public String hotel(Model model) {
		model.addAttribute("pageTitle", "숙소 목록");
		model.addAttribute("currentMenu", "호텔리스트");
		model.addAttribute("menuGroup", "숙소 관리");
		return "admin/hotel";
	}

	@GetMapping("/hotel/{hotelCode}")
	public String hotelView(@PathVariable("hotelCode") int hotelCode, Model model) {
		model.addAttribute("pageTitle", "숙소 상세");
		model.addAttribute("currentMenu", "호텔리스트");
		model.addAttribute("menuGroup", "숙소 관리");
		model.addAttribute("hotelCode", hotelCode);
		return "admin/hotel_view";
	}

	@GetMapping("/hotel/sections")
	public String hotelSections(Model model) {
		model.addAttribute("pageTitle", "추천숙소 테마 관리");
		model.addAttribute("currentMenu", "추천섹션 구분관리");
		model.addAttribute("menuGroup", "숙소 관리");
		return "admin/hotel_section";
	}

	@GetMapping("/hotel/section-items")
	public String hotelSectionItems(Model model) {
		model.addAttribute("pageTitle", "추천숙소 테마별 설정");
		model.addAttribute("currentMenu", "추천섹션 호텔관리");
		model.addAttribute("menuGroup", "숙소 관리");
		return "admin/hotel_section_items";
	}

	@GetMapping("/hotel/collect")
	public String hotelCollect(Model model) {
		model.addAttribute("pageTitle", "데이터 파이프라인 관리");
		model.addAttribute("currentMenu", "호텔 데이터 수집");
		model.addAttribute("menuGroup", "숙소 관리");
		return "admin/hotel_collect";
	}
}
