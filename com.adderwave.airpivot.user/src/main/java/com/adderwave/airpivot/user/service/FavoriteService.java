package com.adderwave.airpivot.user.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.user.dto.Favorite;
import com.adderwave.airpivot.user.mapper.FavoriteMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavoriteService {
	
	private final FavoriteMapper fm;
	
	// 찜 있는지 확인
	public Integer favoriteSelect(String id, Integer productId) {
		return fm.favoriteSelect(id, productId);
	}
	
	// 찜 하기
	public Integer favoriteInsert(Favorite fdto) {
		return fm.favoriteInsert(fdto);
	}
	
	// 찜 리스트 출력
	public List<Map<String, Object>> favoriteList(String id){
		return fm.favoriteList(id);
	}
	
	// 찜 삭제
	public Integer favoriteDelete(String id, Integer productId) {
		return fm.favoriteDelete(id, productId);
	}
}
