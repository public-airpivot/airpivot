package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Review;

@Mapper
public interface ReviewMapper {
	void reviewInsert(Review rdto);
	List<Review> reviewList(Integer productId);
	void viewCount(Integer ridx);
	Review reviewDetail(Integer ridx);
	Integer reviewUpdate(Review rdto);
	void deleteByProductId(@Param("productId") Long productId);
}
