package com.adderwave.airpivot.user.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Banner;
import com.adderwave.airpivot.user.mapper.BannerMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BannerService {
	
	private final BannerMapper bm;
	
	private final FileUploadService fileuploadservice;
	
	// 배너 출력
	public List<Banner> bannerSelect(String btype){
		return bm.bannerSelect(btype);
	}
	
	// 배너 등록
	public void bannerInsert(Banner bdto, MultipartFile uploadFile) {
		if (uploadFile == null || uploadFile.isEmpty()) {
			throw new RuntimeException("배너 이미지를 첨부해주세요.");
		}
		if (bdto.getBURL() == null || bdto.getBURL().trim().isEmpty()) {
			throw new RuntimeException("배너 URL을 입력해주세요.");
		}
		if ("MAIN".equals(bdto.getBTYPE())) {
	        int count = bm.mainBannerCount();
	        if (count >= 5) {
	            throw new RuntimeException("메인 배너는 최대 5개까지만 등록 가능합니다.");
	        }
	    }

        String savedFilePath = fileuploadservice.saveFile(uploadFile);
        bdto.setBIMG(savedFilePath);
        bm.bannerInsert(bdto);
    }
	
	// 배너 수정
	public void bannerUpdate(Banner bdto) {
        bm.bannerUpdate(bdto); 
    }
	
	// 배너 상세조회
	public Banner bannerDetail(Integer bidx) {
	    return bm.bannerDetail(bidx);
	}
	
	// 배너 삭제
	public void bannerDelete(Integer bidx) {
        bm.bannerDelete(bidx);
    }
	
	// 사용자 메인 페이지 배너 출력
	public List<Banner> userMainBanner(){
		return bm.userMainBanner();
	}

	// ===== HERO 전용 =====

	public List<Banner> heroList() {
		return bm.heroList();
	}

	public Banner heroBySlot(String tab, String layer) {
		Banner p = new Banner();
		p.setBTAB(tab);
		p.setBLAYER(layer);
		return bm.heroBySlot(p);
	}

	/**
	 * 히어로 슬롯의 이미지/포커스/회전/카피를 일괄 갱신.
	 * uploadFile이 null/empty면 기존 BIMG 유지(= 텍스트/설정만 갱신).
	 */
	public void heroUpdate(Banner bdto, MultipartFile uploadFile) {
		if (uploadFile != null && !uploadFile.isEmpty()) {
			String path = fileuploadservice.saveHeroWebp(uploadFile, bdto.getBTAB(), bdto.getBLAYER());
			bdto.setBIMG(path);
		} else {
			Banner existing = heroBySlot(bdto.getBTAB(), bdto.getBLAYER());
			if (existing != null) bdto.setBIMG(existing.getBIMG());
		}
		bm.heroUpdate(bdto);
	}

	public void heroReset(String tab, String layer) {
		Banner p = new Banner();
		p.setBTAB(tab);
		p.setBLAYER(layer);
		bm.heroReset(p);
	}
}
