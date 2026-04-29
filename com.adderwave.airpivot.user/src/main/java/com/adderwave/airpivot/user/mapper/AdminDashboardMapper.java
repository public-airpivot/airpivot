package com.adderwave.airpivot.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 관리자 대시보드 KPI 집계 전용 매퍼.
 * 기존 기능별 매퍼(Member, Product, Qa, Estimate, PackageReservation) 들을 건드리지 않고
 * count 쿼리만 이 매퍼에 모아둔다.
 */
@Mapper
public interface AdminDashboardMapper {

    /** 오늘 등록된 유효 패키지 예약 (취소 제외) */
    int countNewReservationsToday();

    /** 취소 상태 패키지 예약 (사용자취소/자동취소/관리자취소) */
    int countCanceledReservations();

    /** N일 이내 판매기간 만료 예정인 판매중 상품 */
    int countExpiringProducts(@Param("days") int days);

    /** 오늘 가입한 회원 */
    int countNewMembersToday();

    /** 미답변 1:1 문의 (QSTATUS='W') */
    int countUnansweredQa();

    /** 처리 대기/요청 단계 견적 */
    int countPendingEstimates();

    /** 최근 N일 일자별 예약 추이 (신규/취소 분리) */
    List<Map<String, Object>> reservationTrendsDaily(@Param("days") int days);

    /** 최근 N일 예약 상태 분포 */
    List<Map<String, Object>> reservationStatusDistribution(@Param("days") int days);

    /** 최근 공지사항 N건 */
    List<Map<String, Object>> recentNotices(@Param("limit") int limit);

    /** 최근 신규회원 N건 */
    List<Map<String, Object>> recentMembers(@Param("limit") int limit);

    /** 최근 미답변 문의 N건 */
    List<Map<String, Object>> recentUnansweredQa(@Param("limit") int limit);

    /** 최근 견적요청 N건 */
    List<Map<String, Object>> recentEstimates(@Param("limit") int limit);

    /** 최근 패키지 예약 N건 (PRODUCT 조인) */
    List<Map<String, Object>> recentPackageReservations(@Param("limit") int limit);
}
