package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Review;
import com.adderwave.airpivot.user.service.ReviewService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {
	
	private final ReviewService rs;
	
	// 후기 등록
	@PostMapping("/insert")
	public ResponseEntity<Map<String, String>>reviewInsert(@ModelAttribute Review rdto,@RequestParam(value = "file", required = false) MultipartFile file) {
		try {
			rs.reviewInsert(rdto, file); 
			return ResponseEntity.status(201).body(Map.of("result", "후기가 등록 되었습니다."));
		} catch (Exception e) {
			return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
		}
	}
	
	// 리뷰 리스트
	@GetMapping
	public List<Review> reviewList(
			@RequestParam("productId") Integer productId){
		return rs.reviewList(productId);
	}
	
	// 리뷰 상세
	@GetMapping("/{ridx}")
	public ResponseEntity<Review> reviewDetail(@PathVariable("ridx") Integer ridx) {
	    Review rdto = rs.reviewDetail(ridx);
	    if (rdto == null) {
	        return ResponseEntity.status(404).build();
	    }
	    return ResponseEntity.ok(rdto);
	}
	
	// 리뷰 수정
	@PutMapping("/{ridx}")
	public ResponseEntity<Map<String, String>> reviewUpdate(
	        Review rdto, @RequestParam(value = "file", required = false) MultipartFile file) {
		String result = "";
		result = rs.reviewUpdate(rdto, file);
		if("no".equals(result)) {
			return ResponseEntity.badRequest().body(Map.of("error", "BAD_REQUEST", "message", "비밀번호가 일치하지 않습니다."));
		}
		
	    return ResponseEntity.ok(Map.of("result", "리뷰가 정상적으로 수정되었습니다."));
	}
}
