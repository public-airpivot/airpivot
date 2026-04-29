package com.adderwave.airpivot.web.controller;

import java.util.HashMap;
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

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class FavoriteController {
	
	@Value("${api.user-url}")
	private String userUrl;
	
	@GetMapping("/favorite")
	public String favorite(HttpSession session, Model m) {
		String id = (String) session.getAttribute("id");
	    
	    if (id == null) {
	        return "redirect:/user/login";
	    }
		
	    List<Map<String, Object>> flist = WebClient.create(userUrl)
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/favorite/list")
                        .queryParam("id", id)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
	    
	    m.addAttribute("flist", flist);
		return "user/favorite";
	}
	
	@GetMapping("/favorite/add")
	@ResponseBody
	public String favoriteAdd(HttpSession session, @RequestParam("productId") Integer productId) {
		String id = (String)session.getAttribute("id");
		
		if (id == null) {
	        return "<script>"
	             + "alert('로그인이 필요한 서비스입니다.');"
	             + "location.href='/user/login';"
	             + "</script>";
	    }
		
		Map<String, Object> map = new HashMap<>();
	    map.put("ID", id);
	    map.put("PRODUCT_ID", productId);
		
		Map<String, String> response = WebClient.create(userUrl)
				.post()
				.uri("/favorite/insert")
				.bodyValue(map)
				.retrieve()
		        .bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
		        .block();
		
		String result = response.get("result");
		
		String message = "";
		if("fail".equals(result)) {
	        message = "이미 찜한 상품입니다.";
	    } else {
	        message = "찜 목록에 추가되었습니다.";
	    }
		
		String html = "<script>"
				+ "alert('" + message + "');"
						+ "history.go(-1);"
						+ "</script>";
		
		return html;
	}
	
	@GetMapping("/favorite/delete")
	@ResponseBody
	public String favoriteDelete(HttpSession session, @RequestParam("productId") Integer productId) {
	    String id = (String) session.getAttribute("id");
	    
	    WebClient.create(userUrl)
		    .delete()
		    .uri(uriBuilder -> uriBuilder
		        .path("/favorite/delete")
		        .queryParam("id", id)
		        .queryParam("productId", productId)
		        .build())
		    .retrieve()
		    .bodyToMono(String.class)
		    .block();
	            
	    return "<script>"
	    		+ "alert('삭제되었습니다.');"
	    		+ "location.href='/user/favorite';"
	    		+ "</script>";
	}
}
