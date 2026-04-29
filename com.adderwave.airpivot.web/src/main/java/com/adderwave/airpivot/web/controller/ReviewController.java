package com.adderwave.airpivot.web.controller;

import java.io.PrintWriter;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class ReviewController {

	@Value("${api.user-url}")
	private String apiUrl;
	
	@GetMapping("review-write")
	public String reviewwrite(@RequestParam("id") Integer id, Model m, HttpSession session) {
		if(session.getAttribute("loginMember") == null) {
			return "redirect:/user/login";
		}
		
		try {
	        Map<String, Object> product = WebClient.create(apiUrl)
	                .get()
	                .uri("/products/" + id)
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	                .block();

	        m.addAttribute("p", product);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return "redirect:/user/package";
	    }
		return "user/review_write";
	}
	
	@GetMapping("review-view")
	public String reviewview(Model m,
			@RequestParam("id") Integer id,
			@RequestParam("ridx") Integer ridx) {
		try {
			Map<String, Object> product = WebClient.create(apiUrl)
					.get()
					.uri("/products/" + id)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			
			m.addAttribute("p", product);
			
			Map<String, Object> review = WebClient.create(apiUrl)
					.get()
					.uri("/review/" + ridx)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			
			m.addAttribute("r", review);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "user/review_view";
	}
	
	@GetMapping("review-edit")
	public String reviewEdit(@RequestParam("id") Integer id,
			@RequestParam("ridx") Integer ridx,
			Model m, HttpSession session) {
		if(session.getAttribute("loginMember") == null) {
			return "redirect:/user/login";
		}
		
		try {
	        Map<String, Object> product = WebClient.create(apiUrl)
	                .get()
	                .uri("/products/" + id)
	                .retrieve()
	                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
	                .block();

	        m.addAttribute("p", product);
	        
	        Map<String, Object> review = WebClient.create(apiUrl)
					.get()
					.uri("/review/" + ridx)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
					.block();
			
			m.addAttribute("r", review);

	    } catch (Exception e) {
	        e.printStackTrace();
	        return "redirect:/user/package";
	    }
		return "user/review_edit";
	}
	

	@PostMapping("/review-update")
	public void reviewUpdate(
	        @RequestParam("RIDX") Integer ridx,
	        @RequestParam("PRODUCT_ID") Integer id,
	        @RequestParam("RTITLE") String rtitle,    
	        @RequestParam("RCONTENT") String rcontent,
	        @RequestParam("RPW") String rpw,          
	        @RequestParam(value="file", required=false) MultipartFile file,
	        HttpServletResponse res) throws Exception {

	    res.setContentType("text/html; charset=UTF-8");
	    PrintWriter pw = res.getWriter();

	    try {
	        MultipartBodyBuilder builder = new MultipartBodyBuilder();
	        builder.part("RIDX", ridx);
	        builder.part("RTITLE", rtitle);
	        builder.part("RCONTENT", rcontent);
	        builder.part("RPW", rpw);
	        if (file != null && !file.isEmpty()) builder.part("file", file.getResource());

	        WebClient.create(apiUrl)
	                .put()
	                .uri("/review/"+ridx)
	                .body(BodyInserters.fromMultipartData(builder.build()))
	                .retrieve()
	                .bodyToMono(String.class)
	                .block();

	        pw.println("<script>alert('리뷰가 정상적으로 수정되었습니다.'); location.href='/user/review-view?ridx=" + ridx + "&id=" + id + "';</script>");
	        pw.flush();

	    } catch (Exception e) {
	        e.printStackTrace();
	        
	        pw.println("<script>alert('비밀번호가 일치하지 않습니다.'); history.back();</script>");
	        pw.flush();
	    }
	}
}

