package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Banner;
import com.adderwave.airpivot.user.service.BannerService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/banner")
@RequiredArgsConstructor
public class BannerController {
	
	private final BannerService bs;
	
	// 배너 출력
	@GetMapping("/{btype}")
    public ResponseEntity<List<Banner>> bannerList(@PathVariable("btype") String btype) {
        List<Banner> blist = bs.bannerSelect(btype);
        
        return ResponseEntity.ok(blist);
    }
	
	// 배너 등록
	@PostMapping("/insert")
    public ResponseEntity<Map<String, String>> bannerinsert(Banner bdto, @RequestParam(value = "file", required = false) MultipartFile file) {
		try {
            bs.bannerInsert(bdto, file);
            return ResponseEntity.status(201).body(Map.of("result", "배너가 등록되었습니다."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
	
	// 배너수정
	@PutMapping("/{bidx}")
	public ResponseEntity<Map<String, String>> bannerUpdate(
	        @PathVariable("bidx") Integer bidx, 
	        @RequestBody Banner bdto) {
	    bdto.setBIDX(bidx);
	    bs.bannerUpdate(bdto);
	    return ResponseEntity.status(201).body(Map.of("result", "배너가 정상적으로 수정되었습니다."));
	}
	
	// 배너 상세조회
	@GetMapping("/detail")
	public ResponseEntity<Banner> getBannerDetail(@RequestParam("bidx") Integer bidx) {
	    Banner banner = bs.bannerDetail(bidx);
	    return ResponseEntity.ok(banner);
	}
	
	// 배너 삭제
	@DeleteMapping("/{bidx}")
	public ResponseEntity<Void> qaDelete(@PathVariable("bidx") Integer bidx) {
	        bs.bannerDelete(bidx);
	        return ResponseEntity.noContent().build();
	}
	
	// 사용자 메인 배너 출력
	@GetMapping("/display")
	public ResponseEntity<List<Banner>> userMainBanner() {
	    List<Banner> list = bs.userMainBanner();
	    return ResponseEntity.ok(list);
	}

	// ===== HERO 전용 =====

	// 히어로 8 슬롯 전체 조회
	@GetMapping("/hero")
	public ResponseEntity<List<Banner>> heroList() {
		return ResponseEntity.ok(bs.heroList());
	}

	// 히어로 슬롯 업데이트 (이미지 + focus + rotate + 카피)
	@PostMapping("/hero")
	public ResponseEntity<Map<String, String>> heroUpdate(
			Banner bdto,
			@RequestParam(value = "file", required = false) MultipartFile file) {
		try {
			bs.heroUpdate(bdto, file);
			return ResponseEntity.ok(Map.of("result", "히어로 이미지가 저장되었습니다."));
		} catch (RuntimeException e) {
			return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
		}
	}

	// 히어로 슬롯 초기화 (이미지/카피/focus/rotate 모두 초기값으로)
	@PostMapping("/hero/reset")
	public ResponseEntity<Map<String, String>> heroReset(
			@RequestParam("tab") String tab,
			@RequestParam("layer") String layer) {
		try {
			bs.heroReset(tab, layer);
			return ResponseEntity.ok(Map.of("result", "히어로 슬롯이 초기화되었습니다."));
		} catch (RuntimeException e) {
			return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
		}
	}
}
