package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.adderwave.airpivot.user.dto.Banner;

@Mapper
public interface BannerMapper {
	Banner bannerMain();
	void bannerInsert(Banner bdto);
	void bannerUpdate(Banner bdto);
	int mainBannerCount();
	List<Banner> bannerSelect(String btype);
	Banner bannerDetail(Integer bidx);
	void bannerDelete(Integer bidx);
	List<Banner> userMainBanner();

	// HERO 전용
	List<Banner> heroList();
	Banner heroBySlot(Banner param); // BTAB + BLAYER로 조회
	void heroUpdate(Banner bdto);    // 이미지 경로 + focus + rotate + 카피 업데이트
	void heroReset(Banner param);    // BTAB + BLAYER 슬롯을 초기값으로 되돌리기
}
