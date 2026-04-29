package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.adderwave.airpivot.user.dto.LiveVideo;

import com.adderwave.airpivot.user.dto.LiveVideoSaveRequest;
import com.adderwave.airpivot.user.service.LiveVideoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LiveVideoController {

    private final LiveVideoService liveVideoService;

    @GetMapping("/live-videos/display")
    public ResponseEntity<List<LiveVideo>> getDisplayLiveVideos() {
        return ResponseEntity.ok(liveVideoService.getDisplayLiveVideos());
    }

    @GetMapping("/admin/live-videos")
    public ResponseEntity<List<LiveVideo>> getAdminLiveVideos() {
        return ResponseEntity.ok(liveVideoService.getAdminLiveVideoList());
    }

    @GetMapping("/admin/live-videos/{liveVideoId}")
    public ResponseEntity<?> getAdminLiveVideoDetail(@PathVariable("liveVideoId") Long liveVideoId) {
        LiveVideo detail = liveVideoService.getLiveVideoDetail(liveVideoId);
        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }

    @PostMapping("/admin/live-videos")
    public ResponseEntity<Map<String, Object>> createLiveVideo(@RequestBody LiveVideoSaveRequest request) {
        Long id = liveVideoService.createLiveVideo(request);
        return ResponseEntity.ok(Map.of(
                "result", "LIVE 영상이 등록되었습니다.",
                "liveVideoId", id
        ));
    }

    @PutMapping("/admin/live-videos/{liveVideoId}")
    public ResponseEntity<Map<String, Object>> updateLiveVideo(
            @PathVariable("liveVideoId") Long liveVideoId,
            @RequestBody LiveVideoSaveRequest request) {

        boolean success = liveVideoService.updateLiveVideo(liveVideoId, request);
        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "result", "LIVE 영상이 수정되었습니다.",
                "liveVideoId", liveVideoId
        ));
    }

    @DeleteMapping("/admin/live-videos/{liveVideoId}")
    public ResponseEntity<Map<String, Object>> deleteLiveVideo(@PathVariable("liveVideoId") Long liveVideoId) {
        boolean success = liveVideoService.deleteLiveVideo(liveVideoId);
        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "result", "LIVE 영상이 삭제되었습니다.",
                "liveVideoId", liveVideoId
        ));
    }
}