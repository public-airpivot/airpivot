package com.adderwave.airpivot.web.controller;

import com.adderwave.airpivot.web.util.ShareCodec;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * 상품 공유 단축 URL.
 * - GET /api/share/package/{productId} → 7자리 영숫자 code JSON 반환 (DB 없이 결정적 인코딩)
 * - GET /s/{code}                      → 원래 상품 상세 페이지로 302 redirect
 *
 * 도메인 뒤 경로가 `user/package-view?id=...` 로 노출되지 않고 `/s/aB3x9Kp` 형태가 되도록.
 */
@Controller
public class ShareLinkController {

    @GetMapping("/api/share/package/{productId}")
    @ResponseBody
    public Map<String, String> encodePackage(@PathVariable("productId") long productId) {
        return Map.of("code", ShareCodec.encode(productId));
    }

    @GetMapping("/s/{code}")
    public String resolve(@PathVariable("code") String code) {
        long pid = ShareCodec.decode(code);
        if (pid <= 0) {
            return "redirect:/user/package";
        }
        return "redirect:/user/package-view?id=" + pid;
    }
}
