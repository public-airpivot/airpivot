package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.config.RegionMapping;
import com.adderwave.airpivot.api.hotel.entity.HotelInfo;
import com.adderwave.airpivot.api.hotel.repository.HotelExchangeRateRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelFacilityRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelImageRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelInfoRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelInterestPointRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelRoomFacilityRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelRoomRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelTerminalRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HotelSearchServiceTest {

    private final HotelInfoRepository hotelInfoRepo = mock(HotelInfoRepository.class);
    private final HotelSearchService service = new HotelSearchService(
            hotelInfoRepo,
            mock(HotelImageRepository.class),
            mock(HotelFacilityRepository.class),
            mock(HotelInterestPointRepository.class),
            mock(HotelTerminalRepository.class),
            mock(HotelRoomRepository.class),
            mock(HotelRoomFacilityRepository.class),
            mock(HotelExchangeRateRepository.class),
            new RegionMapping(),
            mock(HotelAdminService.class),
            mock(HotelCollectService.class)
    );

    @Test
    void searchOptionsOnlyIncludeHotelsThatCanAppearInSearchResults() {
        when(hotelInfoRepo.findAll()).thenReturn(List.of(
                hotel(101, "ZA", "CPT", "Cape Town", true, "150000", 1),
                hotel(102, "ZA", "JNB", "Johannesburg", true, "0", 2),
                hotel(103, "ZA", "DUR", "Durban", false, "170000", 3)
        ));

        Map<String, Object> result = service.getSearchOptions();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> regions = (List<Map<String, Object>>) result.get("regions");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> africa = (List<Map<String, Object>>) regions.stream()
                .filter(region -> "아프리카·중동".equals(region.get("name")))
                .findFirst()
                .orElseThrow()
                .get("countries");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> destinations = (List<Map<String, Object>>) africa.get(0).get("destinations");

        assertEquals(1, africa.size());
        assertEquals("ZA", africa.get(0).get("code"));
        assertEquals(1, destinations.size());
        assertEquals("CPT", destinations.get(0).get("code"));
    }

    @Test
    void cityTopHotelsExcludeHotelsWithoutVisibleSalePrice() {
        when(hotelInfoRepo.findAll()).thenReturn(List.of(
                hotel(201, "ZA", "CPT", "Cape Town", true, "180000", 2),
                hotel(202, "ZA", "CPT", "Cape Town", true, "0", 1),
                hotel(203, "ZA", "JNB", "Johannesburg", true, "220000", 1)
        ));

        List<Map<String, Object>> result = service.getCityTopHotels();

        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(card -> Integer.valueOf(202).equals(card.get("hotelCode"))));
    }

    private HotelInfo hotel(int hotelCode, String countryCode, String destinationCode, String destinationName,
                            boolean isActive, String salePrice, int ranking) {
        HotelInfo hotel = new HotelInfo();
        hotel.setHotelCode(hotelCode);
        hotel.setCountryCode(countryCode);
        hotel.setDestinationCode(destinationCode);
        hotel.setDestinationName(destinationName);
        hotel.setNameKo(destinationName + " 호텔");
        hotel.setIsActive(isActive);
        hotel.setSalePrice(new BigDecimal(salePrice));
        hotel.setRanking(ranking);
        hotel.setThumbnail("/test.jpg");
        return hotel;
    }
}
