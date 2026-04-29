package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Popup;

@Mapper
public interface PopupMapper {
	int countPopup();
	//리스트 조회
	List<Popup> getPopupList();
	//특정 팝업 상세 조회
	Popup getPopup(@Param("popupNo") int popupNo);
	//신규 팝업 등록
	void insertPopup(Popup popup);
	//기존 팝업 수정
	void updatePopup(Popup popup);
	//삭제
	void deletePopup(@Param("popupNo") int popupNo);

	//현재 띄워야 하는 활성 팝업 가져오기(user에 띄울거임)
	List<Popup> getActivePopupList();
}
