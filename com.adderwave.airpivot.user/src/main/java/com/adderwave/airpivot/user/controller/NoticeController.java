package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.adderwave.airpivot.user.config.GlobalExceptionHandler;
import com.adderwave.airpivot.user.dto.Notice;
import com.adderwave.airpivot.user.service.NoticeService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final GlobalExceptionHandler globalExceptionHandler;

	private final NoticeService noticeservice;
	
	@GetMapping
	public ResponseEntity<Map<String, Object>> list(
			@RequestParam(name = "page", defaultValue = "1") int page,
	        @RequestParam(name = "searchType", required = false, defaultValue = "") String searchType,
	        @RequestParam(name = "searchKeyword", required = false, defaultValue = "") String searchKeyword) {
	
		return ResponseEntity.ok(noticeservice.getNoticePage(page, searchType, searchKeyword));
	}
	
	@PostMapping(consumes = "multipart/form-data")
	public ResponseEntity<Map<String, String>> create(@ModelAttribute Notice notcie, 
			@RequestPart(value = "file", required = false) MultipartFile file) {
		try {
			noticeservice.registerNotice(notcie, file);
			return ResponseEntity.status(201).body(Map.of("result", "공지사항이 등록 되었습니다."));
		} catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("result", "등록 중 오류가 발생했습니다."));
        }
	}
	
	//상세 조회
    @GetMapping("/{noticeNo}")
    public ResponseEntity<Notice> detail(@PathVariable(name="noticeNo") int noticeNo) {
        return ResponseEntity.ok(noticeservice.getNoticeDetail(noticeNo));
    }

    //수정용
    @PutMapping(value = "/{noticeNo}", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> update(
            @PathVariable(name="noticeNo") int noticeNo,
            @ModelAttribute Notice notice,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            notice.setNoticeNo(noticeNo);
            noticeservice.modifyNotice(notice, file);
            return ResponseEntity.ok(Map.of("result", "수정되었습니다."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("result", "수정 실패"));
        }
    }
    
    @DeleteMapping("/{noticeNo}")
	public ResponseEntity<Map<String, String>> delete(@PathVariable(name = "noticeNo") int noticeNo) {
		try {
			noticeservice.removeNotice(noticeNo);
			return ResponseEntity.ok(Map.of("result", "삭제되었습니다."));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of("result", "삭제 실패"));
		}
	}
}

