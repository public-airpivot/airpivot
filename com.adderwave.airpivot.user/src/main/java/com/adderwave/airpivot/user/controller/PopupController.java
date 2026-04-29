package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Popup;
import com.adderwave.airpivot.user.service.PopupService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/popups")
@RequiredArgsConstructor
public class PopupController {

    private final PopupService popupservice;

    //목록조회
    @GetMapping
    public ResponseEntity<List<Popup>> list() {
        return ResponseEntity.ok(popupservice.getPopupList());
    }

    @GetMapping("/{popupNo}")
    public ResponseEntity<Popup> get(@PathVariable("popupNo") int popupNo) {
        Popup popup = popupservice.getPopup(popupNo);
        return popup != null ? ResponseEntity.ok(popup) : ResponseEntity.notFound().build();
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> create(
            @ModelAttribute Popup popup,
            @RequestPart("file") MultipartFile file) {
        try {
            popupservice.registerPopup(popup, file);
            return ResponseEntity.status(201).body(Map.of("result", "팝업 등록 완료"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("result", e.getMessage()));
        }
    }

    @PutMapping(value = "/{popupNo}", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> update(
            @PathVariable("popupNo") int popupNo,
            @ModelAttribute Popup popup,
            @RequestPart(value = "file", required = false) MultipartFile file) {
    	
    	Popup existing = popupservice.getPopup(popupNo);
        if (existing == null) {
            return ResponseEntity.status(404).body(Map.of("result", "해당 팝업이 존재하지 않습니다."));
        }
    	
        try {
            popup.setPopupNo(popupNo);
            popupservice.updatePopup(popup, file);
            return ResponseEntity.ok(Map.of("result", "팝업 수정 완료"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("result", e.getMessage()));
        }
    }

    @DeleteMapping("/{popupNo}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable("popupNo") int popupNo) {
        try {
            popupservice.deletePopup(popupNo);
            return ResponseEntity.ok(Map.of("result", "팝업 삭제 완료"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("result", e.getMessage()));
        }
    }
    
    
    @GetMapping("/active")
    public ResponseEntity<List<Popup>> activeList(){
    	return ResponseEntity.ok(popupservice.getActivePopups());
    }
    
    
    
}