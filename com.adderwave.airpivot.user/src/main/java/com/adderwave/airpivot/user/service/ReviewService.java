package com.adderwave.airpivot.user.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Review;
import com.adderwave.airpivot.user.mapper.ReviewMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {
	
	private final ReviewMapper rm;
	
	private final FileUploadService fileuploadservice;
	
	// 리뷰 등록
	public void reviewInsert(Review rdto,  MultipartFile file) {
		if (file != null && !file.isEmpty()) {
            String savedFilePath = fileuploadservice.saveFile(file);
            rdto.setRIMG(savedFilePath);
        }
		rm.reviewInsert(rdto);
    }
	
	// 리뷰 리스트
	public List<Review> reviewList(Integer productId){
        return rm.reviewList(productId);
    }
	
	// 상세 리뷰
	public Review reviewDetail(Integer ridx) {
		// 조회수
		rm.viewCount(ridx);
		return rm.reviewDetail(ridx);
	}
	
	// 리뷰 수정
	public String reviewUpdate(Review rdto, MultipartFile file) {
		if (file != null && !file.isEmpty()) {
            String savedFilePath = fileuploadservice.saveFile(file);
            rdto.setRIMG(savedFilePath);
        }
		
		Integer result = rm.reviewUpdate(rdto);
		if(result == 0) {
			return "no";
		}
		return "ok";
	}
}
