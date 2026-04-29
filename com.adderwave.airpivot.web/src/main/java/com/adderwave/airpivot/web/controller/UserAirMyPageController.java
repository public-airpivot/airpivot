package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user/air")
public class UserAirMyPageController {

    @GetMapping("/my")
    public String myReservationsPage() {
        return "user/air_my";
    }
}