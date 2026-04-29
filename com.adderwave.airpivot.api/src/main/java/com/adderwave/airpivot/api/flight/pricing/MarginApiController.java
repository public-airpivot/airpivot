package com.adderwave.airpivot.api.flight.pricing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/admin/flight/margin")
@RequiredArgsConstructor
public class MarginApiController {

	private final MarginPolicyRepository marginPolicyRepository;
	
	@PostMapping("/save")
	public ResponseEntity<String> saveMargin(@RequestBody MarginPolicy policy){
		
		//jparepository의 save 메서드
		marginPolicyRepository.save(policy);
		
		return ResponseEntity.ok("API JAR: 마진 정책이 DB에 저장 완료");
	}
}
