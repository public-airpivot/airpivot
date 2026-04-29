package com.adderwave.airpivot.user.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Favorite;

@Mapper
public interface FavoriteMapper {
	
	Integer favoriteInsert(Favorite fdto);
	Integer favoriteSelect(@Param("id") String id, @Param("productId") Integer productId);
	List<Map<String, Object>> favoriteList(@Param("id") String id);
	Integer favoriteDelete(@Param("id") String id, @Param("productId") Integer productId);
}
