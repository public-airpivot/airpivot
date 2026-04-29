package com.adderwave.airpivot.user.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.user.dto.Qa;
import com.adderwave.airpivot.user.service.QaService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/qa")
@RequiredArgsConstructor
public class QaController {
	
	private final QaService qs;

	@GetMapping
	public ResponseEntity<Map<String, Object>> qaList(
	        @RequestParam(value = "status", defaultValue = "") String status,
	        @RequestParam(value = "part", defaultValue = "all") String part,
	        @RequestParam(value = "search", defaultValue = "") String search,
	        @RequestParam(value = "pg", defaultValue = "1") int pg,
	        @RequestParam(value = "qaEa", defaultValue = "10") int qaEa
	) {
	    if (pg < 1) pg = 1;
	    if (qaEa < 1) qaEa = 10;

	    int startPage = (pg - 1) * qaEa;

	    Map<String, Object> map = new HashMap<>();
	    map.put("status", status);
	    map.put("part", part);
	    map.put("search", search);
	    map.put("startPage", startPage);
	    map.put("qaEa", qaEa);

	    List<Qa> list = qs.qaList(map);

	    int total = 0;
	    if (list != null && !list.isEmpty()) {
	        total = list.get(0).getQCTN();
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("items", list);
	    result.put("total", total);
	    result.put("pg", pg);
	    result.put("qaEa", qaEa);

	    return ResponseEntity.ok(result);
	}
	
	@DeleteMapping("/{qidx}")
	public ResponseEntity<Void> qaDelete(@PathVariable("qidx") Integer qidx) {
	        qs.qaDelete(qidx);
	        return ResponseEntity.noContent().build();
	}
	
	// 질문 상세조회
	@GetMapping("/{qidx}")
	public ResponseEntity<Qa> qaDetail(@PathVariable("qidx") Integer qidx) {
	    Qa qa = qs.qaDetail(qidx);
	    if (qa == null) {
	        return ResponseEntity.status(404).build();
	    }
	    return ResponseEntity.ok(qa);
	}
	
	// 답변 작성
	@PostMapping("/{qidx}")
	public ResponseEntity<Map<String, String>> qaUpdate(
	        @PathVariable("qidx") Integer qidx, 
	        @RequestBody Qa qdto) {
	    qdto.setQIDX(qidx);
	    qs.qaUpdate(qdto);
	    return ResponseEntity.status(201).body(Map.of("result", "답변이 정상적으로 등록되었습니다."));
	}
	
	// 질문 등록
	@PostMapping
	public ResponseEntity<Map<String, String>> qaInsert(@RequestBody Qa qdto) {
		qs.qaInsert(qdto); 
	    return ResponseEntity.status(201).body(Map.of("result", "등록 완료"));
	}
}
