package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class MdProduct {

	@GetMapping("mdproduct")
	public String mdproduct(Model m) {
		return "admin/md_product";
	}
}
