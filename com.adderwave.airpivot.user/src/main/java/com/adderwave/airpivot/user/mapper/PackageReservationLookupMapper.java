package com.adderwave.airpivot.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.adderwave.airpivot.user.dto.PackageReservation;
import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationLookupListResponse;
import com.adderwave.airpivot.user.dto.PackageReservationTravelerResponse;

@Mapper
public interface PackageReservationLookupMapper {

    PackageReservation findByReservationCodeAndReserverPhone(
            @Param("reservationCode") String reservationCode,
            @Param("reserverPhone") String reserverPhone
    );

    List<PackageReservationLookupListResponse> findByReserverInfo(
            @Param("reserverName") String reserverName,
            @Param("reserverPhone") String reserverPhone,
            @Param("reserverEmail") String reserverEmail
    );

    PackageReservationLookupDetailResponse findLookupDetailByReservationId(
            @Param("reservationId") Long reservationId
    );

    List<PackageReservationTravelerResponse> findTravelersByReservationId(
            @Param("reservationId") Long reservationId
    );
}