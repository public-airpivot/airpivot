package com.adderwave.airpivot.web.controller;

import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/user")
public class KtxController {
	
	@Value("${api.api-url}")
	private String apiUrl;
	
	@GetMapping("/ktx")
	public String ktx(Model m) {
		List<String> stationList = WebClient.create(apiUrl)
		        .get()
		        .uri("/ktx/stations")
		        .retrieve()
		        .bodyToMono(new ParameterizedTypeReference<List<String>>() {}) 
		        .block();
	    m.addAttribute("stationList", stationList);
		return "user/ktx";
	}
	
	@GetMapping("/ktx-list")
	public String ktxList(@RequestParam Map<String, Object> allParams, Model m) {
		List<Map<String, Object>> trainList = WebClient.create(apiUrl)
				.get()
	            .uri(uriBuilder -> {
	                uriBuilder.path("/ktx/list");
	                allParams.forEach(uriBuilder::queryParam); 
	                return uriBuilder.build();
	            })
	            .retrieve()
	            .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
	            .block();

	    m.addAttribute("trainList", trainList);
	    m.addAttribute("search", allParams);
		
	    return "user/ktx_list";
	}
	
	@GetMapping("/ktx-reserve")
	public String ktxReserve(@RequestParam Map<String, Object> payInfo, Model m) {
		m.addAttribute("payInfo", payInfo);
	    
	    if (payInfo.containsKey("totalPrice")) {
	        m.addAttribute("totalPrice", Integer.parseInt(payInfo.get("totalPrice").toString()));
	    }
	    
	    m.addAttribute("search", payInfo);
	    
	    return "user/ktx_reserve";
	}
	
	@GetMapping("/ktx-payment")
	public String ktxPayment(@RequestParam("saveId") String saveId, Model m, HttpServletResponse res) {
	    try {
	        Map<String, Object> payInfo = WebClient.create(apiUrl)
	                .get()
	                .uri("/ktx/" + saveId) 
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	                .block();

	        m.addAttribute("payInfo", payInfo);
	        m.addAttribute("saveId", saveId);

	        return "user/ktx_payment"; 
	        
	    } catch (Exception e) {
	        e.printStackTrace();
	        PrintWriter pw = null; 
	        try {
	        	pw = res.getWriter();
	            pw.println("<script>alert('오류가 발생하였습니다.'); history.go(-1);</script>");
	            pw.flush();
	        } catch (Exception ioex) {
	        	e.printStackTrace();
	        } finally {
	        	pw.close();
	        }
	        
	        return null;
	    }
	}
	
	@GetMapping("/ktx-complete")
	public String ktxComplete(@RequestParam("bresno") String bresno, Model m) {
		try {
			Map<String, Object> booking = WebClient.create(apiUrl)
					.get()
					.uri("/ktx/booking/" + bresno)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();

			m.addAttribute("booking", booking);
            
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return "user/ktx_complete";
	}
	
	@GetMapping({"/ktx-booking-list"})
	public String userKtx() {
	    return "user/ktx_app";
	}
}
