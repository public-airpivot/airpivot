package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.user.dto.Favorite;
import com.adderwave.airpivot.user.service.FavoriteService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {
	
	private final FavoriteService fs;
	
	@PostMapping("/insert")
	public ResponseEntity<Map<String, String>> favoriteInsert(@RequestBody Map<String, Object> params){
		
		String id = (String) params.get("ID");
        Integer productId = (Integer) params.get("PRODUCT_ID");
        
        Favorite fdto = new Favorite();
        fdto.setID(id);
        fdto.setPRODUCT_ID(productId);
        
        Integer count = fs.favoriteSelect(id, productId);
	    if(count > 0) {
	    	return ResponseEntity.ok(Map.of("result", "fail"));
	    }
	    else {
	    	fs.favoriteInsert(fdto);
	    	return ResponseEntity.status(201).body(Map.of("result", "success"));
	    }
	}
	
	@GetMapping("/list")
	public ResponseEntity<List<Map<String, Object>>> favoriteList(@RequestParam("id") String id){
		List<Map<String, Object>> favList = fs.favoriteList(id);
	    return ResponseEntity.ok(favList);
	}
	
	@DeleteMapping("/delete")
	public ResponseEntity<Map<String, String>> favoriteDelete(
			@RequestParam("id") String id, 
	        @RequestParam("productId") Integer productId) {
	    
	    fs.favoriteDelete(id, productId);
	    return ResponseEntity.noContent().build();
	}
}
