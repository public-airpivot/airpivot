package com.adderwave.airpivot.user.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.PackageReservation;
import com.adderwave.airpivot.user.dto.PackageReservationTraveler;


@Mapper
public interface PackageReservationMapper {
	
	int updateDepartureSeatsForHold(@Param("departureId") Long departureId, @Param("count") int count);

	int updateDepartureSeatsForRelease(@Param("departureId") Long departureId, @Param("count") int count);
	
	int countByReservationCode(@Param("reservationCode") String reservationCode);
	
	void insertPackageReservation(PackageReservation dto);

    void insertPackageReservationTraveler(PackageReservationTraveler dto);
	
	PackageReservation selectPackageReservationById(@Param("reservationId") Long reservationId);
	
	List<PackageReservationTraveler> selectPackageReservationTravelersByReservationId(@Param("reservationId") Long reservationId);
	
	int selectAdminPackageReservationCount(@Param("status") String status, @Param("searchType") String searchType, @Param("searchKeyword") String searchKeyword);
	
	List<Map<String, Object>> selectAdminPackageReservationList(@Param("offset") int offset, @Param("size") int size, @Param("status") String status, @Param("searchType") String searchType, @Param("searchKeyword") String searchKeyword);
	
	Map<String, Object> selectAdminPackageReservationDetail(@Param("reservationId") Long reservationId);
	
	int updatePackageReservationToPaid(@Param("reservationId") Long reservationId);

    int updatePackageReservationToUserCanceled(@Param("reservationId") Long reservationId, @Param("cancelReason") String cancelReason);

    int updatePackageReservationToAutoCanceled(@Param("reservationId") Long reservationId, @Param("cancelReason") String cancelReason);
    
    int updateAdminPackageReservationStatus(@Param("reservationId") Long reservationId, @Param("reservationStatus") String reservationStatus, @Param("holdExpiresAt") LocalDateTime holdExpiresAt);

    int updatePackageReservationToAdminCanceled(@Param("reservationId") Long reservationId, @Param("cancelReason") String cancelReason);
    
    List<PackageReservation> selectExpiredPendingPackageReservations();
    
    Map<String, Object> selectPackageReservationViewById(@Param("reservationId") Long reservationId);
}
