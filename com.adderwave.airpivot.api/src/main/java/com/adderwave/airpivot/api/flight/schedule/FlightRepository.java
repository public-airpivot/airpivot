package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository //db 접근 계층
public interface FlightRepository extends JpaRepository<Flight, Long> {
	
	List<Flight> findByFlightDateAndDepAirportCodeAndArrAirportCodeAndIsSellableTrueOrderByDeptimeAsc(
            LocalDate flightDate, String depAirportCode, String arrAirportCode
    );
	
	//국내 출발지 공항만 조회하려고 삽입
    @Query("select distinct f.depAirportCode from Flight f where f.depAirportCode in :codes order by f.depAirportCode")
    List<String> findDistinctDepartureCodes(@Param("codes") Collection<String> codes);

    @Query("select distinct f.arrAirportCode from Flight f where f.depAirportCode = :dep and f.isSellable = true order by f.arrAirportCode")
    List<String> findDistinctArrivalCodesByDeparture(@Param("dep") String dep);
    
    @Query("select distinct f.airline from Flight f order by f.airline")
    List<String> findDistinctAirlines();
    
    List<Flight> findByFlightDateOrderByDeptimeAsc(LocalDate flightDate);
    
    // 전체 스케줄 백필용 페이징 조회
    Page<Flight> findAllByOrderByIdAsc(Pageable pageable);
    
    //기존 구간 삭제 후 재적재 시킴
    void deleteBySourceSystemAndDepAirportCodeAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
            String sourceSystem,
            String depAirportCode,
            String arrAirportCode,
            String flightType,
            LocalDate startDate,
            LocalDate endDate
    );
    
    //iiac 출발편 전체 삭제용
    void deleteBySourceSystemAndDepAirportCodeAndFlightTypeAndFlightDateBetween(
            String sourceSystem,
            String depAirportCode,
            String flightType,
            LocalDate startDate,
            LocalDate endDate
    );
    
    //iiac 도착편 전체 삭제용
    void deleteBySourceSystemAndArrAirportCodeAndFlightTypeAndFlightDateBetween(
            String sourceSystem,
            String arrAirportCode,
            String flightType,
            LocalDate startDate,
            LocalDate endDate
    );
}