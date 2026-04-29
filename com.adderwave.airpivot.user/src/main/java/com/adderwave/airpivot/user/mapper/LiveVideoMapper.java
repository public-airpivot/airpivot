package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.LiveVideo;
import com.adderwave.airpivot.user.dto.LiveVideoProductLink;

@Mapper
public interface LiveVideoMapper {

	List<LiveVideo> selectDisplayLiveVideos();
	
	List<LiveVideo> selectAdminLiveVideoList();
	
	LiveVideo selectLiveVideoById(@Param("liveVideoId") Long liveVideoId);
	
	List<LiveVideoProductLink> selectDisplayProductsByVideoId(@Param("liveVideoId") Long liveVideoId);
	
	List<LiveVideoProductLink> selectAdminProductsByVideoId(@Param("liveVideoId") Long liveVideoId);
	
	int countProductExists(@Param("productId") Long productId);
	
	void insertLiveVideo(LiveVideo dto);
	
	void updateLiveVideo(LiveVideo dto);
	
	int deleteLiveVideo(@Param("liveVideoId") Long liveVideoId);
	
	void deleteLiveVideoProductsByVideoId(@Param("liveVideoId") Long liveVideoId);

    void insertLiveVideoProduct(LiveVideoProductLink dto);

}
