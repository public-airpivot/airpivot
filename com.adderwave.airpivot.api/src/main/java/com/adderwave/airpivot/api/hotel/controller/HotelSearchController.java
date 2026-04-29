package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.service.HotelSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HotelSearchController {

    private final HotelSearchService searchService;

    @GetMapping("/search")
    public Map<String, Object> search(
            @RequestParam(value = "countryCode", required = false) String countryCode,
            @RequestParam(value = "destinationCode", required = false) String destinationCode,
            @RequestParam(value = "starRating", required = false) String starRating,
            @RequestParam(value = "priceRange", required = false) String priceRange,
            @RequestParam(value = "hasBreakfast", required = false) Boolean hasBreakfast,
            @RequestParam(value = "accommodationTag", required = false) String accommodationTag,
            @RequestParam(value = "segment", required = false) String segment,
            @RequestParam(value = "chainOnly", required = false) Boolean chainOnly,
            @RequestParam(value = "sort", defaultValue = "ranking") String sort,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return searchService.search(countryCode, destinationCode, starRating, priceRange,
                hasBreakfast, accommodationTag, segment, chainOnly, sort, page, size);
    }

    @GetMapping("/cities/top")
    public List<Map<String, Object>> cityTopHotels() {
        return searchService.getCityTopHotels();
    }

    @GetMapping("/{hotelCode}/nearby")
    public List<Map<String, Object>> nearby(@PathVariable("hotelCode") int hotelCode,
                                            @RequestParam(value = "limit", defaultValue = "8") int limit) {
        return searchService.getNearbyHotels(hotelCode, limit);
    }

    @GetMapping("/{hotelCode}")
    public Map<String, Object> detail(@PathVariable("hotelCode") int hotelCode) {
        return searchService.getDetail(hotelCode);
    }

    @GetMapping("/{hotelCode}/rooms")
    public Map<String, Object> rooms(@PathVariable("hotelCode") int hotelCode) {
        return searchService.getRooms(hotelCode);
    }

    @GetMapping("/search/options")
    public Map<String, Object> searchOptions() {
        return searchService.getSearchOptions();
    }
}
