package com.adderwave.airpivot.api.flight.route;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/flight-routes")
@RequiredArgsConstructor
public class RouteMasterApiController {

    private final RouteMasterRepository routeMasterRepository;

    // 1. 전체 노선 조회 API
    @GetMapping
    public List<RouteMaster> getAllRoutes() {
        // 실제로는 페이징이나 검색 조건이 들어가면 좋지만, 일단 전체 조회로 구성
        return routeMasterRepository.findAll();
    }

    // 2. 비행 소요 시간 수정 API
    @PutMapping("/duration")
    @Transactional
    public RouteMaster updateRouteDuration(
            @RequestParam("dep") String dep,
            @RequestParam("arr") String arr,
            @RequestParam("duration") Integer duration) {
        
        RouteMaster route = routeMasterRepository.findByDepAirportAndArrAirport(dep, arr)
                .orElseThrow(() -> new IllegalArgumentException("해당 노선을 찾을 수 없습니다."));
        
        route.setDurationMinutes(duration);
        // JPA Dirty Checking으로 인해 자동 UPDATE 쿼리 발생
        return route;
    }
}