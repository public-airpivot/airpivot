package com.adderwave.airpivot.user.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.Notice;

@Mapper
public interface NoticeMapper {
	//아래 인터페이스는 조건에 맞는 전체 데이터의 갯수 (페이지네이션)
	int getNoticeCount(Map<String, Object> params);
	
	//아래 인터페이스는 페이징 처리용
	List<Notice> getNoticeList(Map<String, Object> params);
	void insertNotice(Notice notice);
	
	//공지사항 상세보기와 업데이트, 조회수 증가 매퍼
	Notice getNoticeDetail(@Param("noticeNo") int noticeNo);
	void increaseViewCount(@Param("noticeNo") int noticeNo);
	void updateNotice(Notice notice);
	
	void deleteNotice(@Param("noticeNo") int noticeNo);
}
