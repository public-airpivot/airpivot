package com.adderwave.airpivot.user.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.adderwave.airpivot.user.dto.Notice;
import com.adderwave.airpivot.user.mapper.NoticeMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeService {

	private final NoticeMapper mapper;
	private final FileUploadService fileuploadservice;
	
	public Map<String, Object> getNoticePage(int page, String searchType, String searchKeyword){
		int limit = 10;
		int offset = (page - 1) * limit;
		
		Map<String, Object> params = Map.of("searchType", searchType, "searchKeyword", searchKeyword, "offset", offset, "limit", limit);
		
		int totalCount = mapper.getNoticeCount(params);
		int totalPages = (int) Math.ceil((double) totalCount / limit);
		List<Notice> list = mapper.getNoticeList(params);
		
		return Map.of("list",list, "totalPages", totalPages, "currentPage", page, "totalCount", totalCount, "limit", limit);
	}
	
	//공지사항 등록 파트
	@Transactional
	public void registerNotice(Notice notice, MultipartFile file) {
		// 파일이 존재하면 하드디스크에 저장 후 경로와 원본이름 세팅
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileuploadservice.saveFile(file);
            notice.setFilePath(fileUrl);
            notice.setFileName(file.getOriginalFilename());
        }
        mapper.insertNotice(notice);
	}
	
	
	@Transactional
	public Notice getNoticeDetail(int noticeNo) {
		mapper.increaseViewCount(noticeNo); //조회수 증가
		return mapper.getNoticeDetail(noticeNo); //그 다음 데이터
	}
	
	@Transactional
	public void modifyNotice(Notice notice, MultipartFile file) {
		if(file != null && !file.isEmpty()) {
			String fileUrl = fileuploadservice.saveFile(file);
			notice.setFilePath(fileUrl);
			notice.setFileName(file.getOriginalFilename());
		}
		mapper.updateNotice(notice);
	}
	
	@Transactional
	public void removeNotice(int noticeNo) {
		mapper.deleteNotice(noticeNo);
	}
}
