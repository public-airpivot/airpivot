package com.adderwave.airpivot.user.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Popup;
import com.adderwave.airpivot.user.mapper.PopupMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PopupService {
	private final PopupMapper mapper;
	private final FileUploadService fileuploadservice;
	
	public List<Popup> getPopupList(){
		return mapper.getPopupList();
	}
	
	public Popup getPopup(int popupNo) {
		return mapper.getPopup(popupNo);
	}
	
	// 등록 (파일 저장 + DB Insert)
	@Transactional
    public void registerPopup(Popup popup, MultipartFile file) {
		
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("팝업 이미지는 필수입니다.");
        }

        String imageUrl = fileuploadservice.saveFile(file);
        popup.setImagePath(imageUrl);

        mapper.insertPopup(popup);
    }
	
	// 수정 (새 파일이 있으면 교체, 없으면 기존 경로 유지)
	@Transactional
    public void updatePopup(Popup popup, MultipartFile file) {
        Popup existing = mapper.getPopup(popup.getPopupNo());

        if (existing == null) {
            throw new IllegalArgumentException("해당 팝업이 존재하지 않습니다.");
        }

        if (file != null && !file.isEmpty()) {
            String newImageUrl = fileuploadservice.saveFile(file);
            popup.setImagePath(newImageUrl);
        } else {
            popup.setImagePath(existing.getImagePath());
        }

        mapper.updatePopup(popup);
    }
    
     // 삭제
	 @Transactional
	 public void deletePopup(int popupNo) {
	    Popup existing = mapper.getPopup(popupNo);
	    if (existing == null) {
	        throw new IllegalArgumentException("해당 팝업이 존재하지 않습니다.");
	    }

	    mapper.deletePopup(popupNo);
	 }
	 
	 
	 //user-page에 팝업 띄우기
	 public List<Popup> getActivePopups(){
		 return mapper.getActivePopupList();
	 }
	 
}
