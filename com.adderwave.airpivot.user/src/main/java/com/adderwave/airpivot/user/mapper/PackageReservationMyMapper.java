package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationMyListResponse;
import com.adderwave.airpivot.user.dto.PackageReservationTravelerResponse;

@Mapper
public interface PackageReservationMyMapper {

    List<PackageReservationMyListResponse> findMyReservations(
            @Param("memberId") String memberId
    );

    PackageReservationLookupDetailResponse findMyReservationDetail(
            @Param("reservationId") Long reservationId,
            @Param("memberId") String memberId
    );

    List<PackageReservationTravelerResponse> findMyTravelers(
            @Param("reservationId") Long reservationId,
            @Param("memberId") String memberId
    );
}