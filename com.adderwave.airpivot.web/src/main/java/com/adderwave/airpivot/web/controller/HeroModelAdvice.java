package com.adderwave.airpivot.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 모든 요청 model에 heroMap을 주입한다.
 * 구조: { tab: { primary: {bimg, bfocus_x, bfocus_y, brotate, blarge, bsmall}, secondary: {...} } }
 * 템플릿에서는 ${heroMap?.hotel?.primary?.bimg} 식으로 접근.
 * (admin 페이지에도 주입되지만 렌더에서 참조 안 하면 영향 없음.)
 */
@ControllerAdvice
public class HeroModelAdvice {

	@Value("${api.user-url}")
	private String userApiUrl;

	@ModelAttribute("heroMap")
	public Map<String, Map<String, Map<String, Object>>> heroMap() {
		Map<String, Map<String, Map<String, Object>>> out = new LinkedHashMap<>();
		try {
			List<Map<String, Object>> list = WebClient.create(userApiUrl)
					.get().uri("/banner/hero")
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
					.block();
			if (list == null) return out;
			for (Map<String, Object> raw : list) {
				// Jackson 이 BSIZE_L / BFOCUS_X 같은 대문자 필드를 bsize_L / bfocus_X 처럼 mixed case 로 직렬화해
				// 템플릿·JS 에서 소문자 키로 접근할 때 null 이 되는 경우가 있다. 전 키를 소문자로 정규화한다.
				Map<String, Object> row = new LinkedHashMap<>();
				for (Map.Entry<String, Object> e : raw.entrySet()) {
					row.put(e.getKey().toLowerCase(), e.getValue());
				}
				String tab = asString(row.get("btab"));
				String layer = asString(row.get("blayer"));
				if (tab == null || layer == null) continue;
				// 템플릿에서 직접 쓸 수 있게 inline style 문자열을 미리 합성한다.
				row.put("cssStyle", buildCssStyle(row));
				out.computeIfAbsent(tab, k -> new LinkedHashMap<>()).put(layer, row);
			}
		} catch (Exception ignore) {
			// 조회 실패 시 빈 맵 반환 (템플릿 fallback으로 기본 이미지 노출됨)
		}
		return out;
	}

	/**
	 * 히어로 row 로 사용자 페이지 inline style 문자열을 조립한다.
	 * - BIMG 가 비어있으면 background-image 없이 CSS 변수 --hero-darken 만 내려 하드코딩 fallback 배경 위에 오버레이만 적용되게 한다.
	 * - BIMG 가 있으면 업로드 이미지만 교체하고, 어두움은 CSS 의 --hero-darken 오버레이로만 제어한다.
	 *   이렇게 해야 기본 히어로에 깔린 고정 gradient 가 새 이미지에 중첩되지 않는다.
	 */
	private String buildCssStyle(Map<String, Object> row) {
		String bimg = asString(row.get("bimg"));
		Object bfocusX = row.get("bfocus_x");
		Object bfocusY = row.get("bfocus_y");
		double darken = 0.0;
		Object bdarken = row.get("bdarken");
		if (bdarken instanceof Number) {
			darken = Math.max(0.0, Math.min(1.0, ((Number) bdarken).doubleValue() / 100.0));
		}
		// BSIZE_L 은 scale 레벨(0~20). 실제 scale%는 100 + lvl*10 (100~300).
		int scaleLevel = 0;
		Object bsizeL = row.get("bsize_l");
		if (bsizeL instanceof Number) {
			scaleLevel = ((Number) bsizeL).intValue();
		} else if (bsizeL != null) {
			try { scaleLevel = Integer.parseInt(String.valueOf(bsizeL).trim()); } catch (Exception ignored) {}
		}
		if (scaleLevel < 0) scaleLevel = 0;
		if (scaleLevel > 20) scaleLevel = 20;
		int scalePct = 100 + scaleLevel * 10;
		StringBuilder sb = new StringBuilder();
		// 이미지가 꽉 채우지 못하는 경우를 대비해 검은 배경 fallback
		sb.append("background-color: #000;");
		if (bimg != null) {
			String fx = bfocusX != null ? String.valueOf(bfocusX) : "50";
			String fy = bfocusY != null ? String.valueOf(bfocusY) : "50";
			// scale 100 = cover, 그 이상은 width 기준 %확대 (auto 로 비율 유지)
			String size = scalePct == 100 ? "cover" : (scalePct + "% auto");
			sb.append(" background-image: url(")
			  .append(bimg).append("); background-position: ").append(fx).append("% ").append(fy)
			  .append("%; background-size: ").append(size).append(";");
		}
		sb.append(" --hero-darken: ").append(darken).append(";");
		return sb.toString();
	}

	private String asString(Object v) {
		if (v == null) return null;
		String s = String.valueOf(v).trim();
		return s.isEmpty() ? null : s;
	}
}
