package com.adderwave.airpivot.web.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserPackageReservationPageController {
	
   @Value("${api.user-url}")
   private String userApiUrl;
   
   @PostMapping("/package-reserve")
   public String packageReserveEntry(@ModelAttribute PackageReserveDraft draft,
                                     HttpSession session) {
       session.setAttribute("packageReserveDraft", draft);
       return "redirect:/user/package-reserve";
   }
   
   @GetMapping("/package-reserve")
   public String packageReservationPage(Model m, HttpSession hs) {
       PackageReserveDraft draft = (PackageReserveDraft) hs.getAttribute("packageReserveDraft");
       if (draft == null) {
           return "redirect:/";
       }
       m.addAttribute("userApiUrl", userApiUrl);
       m.addAttribute("draft", draft);
       return "user/package_reservation";
   }
   
   @GetMapping("/package-payment/{reservationId}")
   public String packagePaymentPage(@PathVariable("reservationId") Long reservationId, Model m) {
       m.addAttribute("userApiUrl", userApiUrl);
       m.addAttribute("reservationId", reservationId);
       return "user/package_payment";
   }
   
   // 구버전 주소로 들어오면 패키지 메인으로 보냄
   @GetMapping("/package-complete")
   public String packageCompleteFallback() {
       return "redirect:/user/package";
   }
   
   @GetMapping("/package-complete/{reservationId}")
   public String packageCompletePage(@PathVariable("reservationId") Long reservationId, Model m) {
       m.addAttribute("userApiUrl", userApiUrl);
       m.addAttribute("reservationId", reservationId);
       return "user/package_complete";
   }
}
