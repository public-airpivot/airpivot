package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.CorpInfo;
import com.adderwave.airpivot.user.service.CorpInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/corp-info")
@RequiredArgsConstructor
public class CorpInfoController {

    private final CorpInfoService service;

    //데이터 조회
    @GetMapping
    public ResponseEntity<CorpInfo> getInfo() {
        CorpInfo info = service.getCorpInfo();
        // 데이터가 없어도 빈 화면을 띄워야 하므로, 404 대신 빈 객체 반환
        if (info == null) {
            info = new CorpInfo(); 
        }
        return ResponseEntity.ok(info);
    }

    //데이터 수정
    @PutMapping
    public ResponseEntity<Map<String, String>> saveInfo(@RequestBody CorpInfo corpInfo) {
        boolean isCreated = service.saveCorpInfo(corpInfo);
        
        if (isCreated) {
            // 팀 규칙: 생성 성공 시 201 Created
            return ResponseEntity.status(201).body(Map.of("result", "회사정보가 최초 등록되었습니다."));
        } else {
            // 팀 규칙: 수정 성공 시 200 OK
            return ResponseEntity.ok(Map.of("result", "회사정보가 성공적으로 수정되었습니다."));
        }
    }
}