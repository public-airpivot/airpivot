package com.adderwave.airpivot.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user/air")
public class UserAirReservationEntryController {

    @GetMapping("/reservations")
    public String reservationEntry(HttpSession session) {
        Object loginId = session.getAttribute("id");

        if (loginId != null && !loginId.toString().isBlank()) {
            return "redirect:/user/air/my";
        }

        return "redirect:/user/air/lookup";
    }
}