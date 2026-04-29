package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class CateProductController {

    @GetMapping("/cateproduct")
    public String adBanner() {
        return "admin/cate_product";
    }
}