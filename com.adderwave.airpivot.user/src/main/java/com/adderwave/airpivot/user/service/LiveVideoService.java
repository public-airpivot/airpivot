package com.adderwave.airpivot.user.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.dto.LiveVideo;
import com.adderwave.airpivot.user.dto.LiveVideoProductLink;
import com.adderwave.airpivot.user.dto.LiveVideoSaveRequest;
import com.adderwave.airpivot.user.mapper.LiveVideoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LiveVideoService {

	private final LiveVideoMapper mapper;
	
		@Transactional(readOnly = true)
	    public List<LiveVideo> getDisplayLiveVideos() {
	        List<LiveVideo> list = mapper.selectDisplayLiveVideos();
	
	        for (LiveVideo video : list) {
	            attachBenefits(video);
	            video.setProducts(mapper.selectDisplayProductsByVideoId(video.getLiveVideoId()));
	        }
	
	        return list;
	    }
	
	
	 	@Transactional(readOnly = true)
	    public List<LiveVideo> getAdminLiveVideoList() {
	        List<LiveVideo> list = mapper.selectAdminLiveVideoList();

	        for (LiveVideo video : list) {
	            attachBenefits(video);
	            video.setProducts(mapper.selectAdminProductsByVideoId(video.getLiveVideoId()));
	        }

	        return list;
	    }
	 
	 
	 	@Transactional(readOnly = true)
	    public LiveVideo getLiveVideoDetail(Long liveVideoId) {
	        LiveVideo video = mapper.selectLiveVideoById(liveVideoId);
	        if (video == null) {
	            return null;
	        }

	        attachBenefits(video);
	        video.setProducts(mapper.selectAdminProductsByVideoId(liveVideoId));
	        return video;
	    }
	 
	 	@Transactional
	    public Long createLiveVideo(LiveVideoSaveRequest request) {
	        LiveVideo video = new LiveVideo();
	        video.setTitle(request.getTitle());
	        video.setDescription(request.getDescription());
	        video.setYoutubeUrl(request.getYoutubeUrl());
	        video.setLiveLabel(request.getLiveLabel());
	        video.setBenefitsText(request.getBenefitsText());
	        video.setDisplayOrder(nvl(request.getDisplayOrder()));
	        video.setIsDisplay(defaultDisplay(request.getIsDisplay()));

	        mapper.insertLiveVideo(video);
	        saveProducts(video.getLiveVideoId(), request.getProducts());
	        return video.getLiveVideoId();
	    }
	 
	 
	 	@Transactional
	    public boolean updateLiveVideo(Long liveVideoId, LiveVideoSaveRequest request) {
	        LiveVideo found = mapper.selectLiveVideoById(liveVideoId);
	        if (found == null) {
	            return false;
	        }

	        found.setTitle(request.getTitle());
	        found.setDescription(request.getDescription());
	        found.setYoutubeUrl(request.getYoutubeUrl());
	        found.setLiveLabel(request.getLiveLabel());
	        found.setBenefitsText(request.getBenefitsText());
	        found.setDisplayOrder(nvl(request.getDisplayOrder()));
	        found.setIsDisplay(defaultDisplay(request.getIsDisplay()));

	        mapper.updateLiveVideo(found);
	        mapper.deleteLiveVideoProductsByVideoId(liveVideoId);
	        saveProducts(liveVideoId, request.getProducts());
	        return true;
	    }
	 	

	    @Transactional
	    public boolean deleteLiveVideo(Long liveVideoId) {
	        LiveVideo found = mapper.selectLiveVideoById(liveVideoId);
	        if (found == null) {
	            return false;
	        }

	        mapper.deleteLiveVideoProductsByVideoId(liveVideoId);
	        mapper.deleteLiveVideo(liveVideoId);
	        return true;
	    }
	    
	    private void saveProducts(Long liveVideoId, List<LiveVideoProductLink> products) {
	        if (products == null || products.isEmpty()) {
	            return;
	        }

	        int order = 1;
	        for (LiveVideoProductLink p : products) {
	            if (p == null || p.getProductId() == null) continue;
	            if (mapper.countProductExists(p.getProductId()) == 0) continue;

	            p.setLiveVideoId(liveVideoId);
	            p.setDisplayOrder(p.getDisplayOrder() == null ? order : p.getDisplayOrder());
	            p.setIsDisplay(defaultDisplay(p.getIsDisplay()));
	            mapper.insertLiveVideoProduct(p);
	            order++;
	        }
	    }
	    
	    private void attachBenefits(LiveVideo video) {
	        String text = video.getBenefitsText();
	        if (text == null || text.isBlank()) {
	            video.setBenefits(Collections.emptyList());
	            return;
	        }
	        
	        List<String> benefits = Arrays.stream(text.split("\\r?\\n"))
	                .map(String::trim)
	                .filter(s -> !s.isBlank())
	                .toList();

	        video.setBenefits(new ArrayList<>(benefits));
	    }
	    
	    private Integer nvl(Integer value) {
	        return value == null ? 0 : value;
	    }

	    private String defaultDisplay(String value) {
	        return (value == null || value.isBlank()) ? "Y" : value;
	    }
	    
	    
}
