package com.adderwave.airpivot.api.hotel.controller;

import com.adderwave.airpivot.api.hotel.service.HotelImportService;
import com.adderwave.airpivot.api.hotel.service.HotelImageDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HotelImportController {

    private final HotelImportService importService;
    private final HotelImageDownloadService imageDownloadService;

    @PostMapping("/import")
    public Map<String, Object> importHotels() {
        return importService.importHotels();
    }

    @PostMapping("/import-prices")
    public Map<String, Object> importPrices() {
        return importService.importPrices();
    }

    @PostMapping("/import-images")
    public Map<String, Object> downloadImages() {
        return imageDownloadService.downloadImages();
    }

    @PostMapping("/import-images/{hotelCode}")
    public Map<String, Object> downloadImagesByHotel(@PathVariable("hotelCode") int hotelCode) {
        return imageDownloadService.downloadImagesByHotelCode(hotelCode);
    }
}
