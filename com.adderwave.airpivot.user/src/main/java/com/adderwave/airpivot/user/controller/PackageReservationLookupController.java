package com.adderwave.airpivot.user.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.user.dto.PackageReservationGuestCancelRequest;
import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationLookupListResponse;
import com.adderwave.airpivot.user.service.PackageReservationLookupService;

import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/package-reservations")
@RequiredArgsConstructor
public class PackageReservationLookupController {

    private final PackageReservationLookupService lookupService;

    @GetMapping("/lookup")
    public ResponseEntity<PackageReservationLookupDetailResponse> lookup(
            @RequestParam("reservationCode") String reservationCode,
            @RequestParam("phone") String phone
    ) {
        return ResponseEntity.ok(
                lookupService.lookupByReservationCodeAndPhone(reservationCode, phone)
        );
    }

    @GetMapping("/find")
    public ResponseEntity<List<PackageReservationLookupListResponse>> find(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("email") String email
    ) {
        return ResponseEntity.ok(
                lookupService.findReservations(name, phone, email)
        );
    }

    @PostMapping("/guest-cancel")
    public ResponseEntity<Map<String, String>> guestCancel(
            @RequestBody PackageReservationGuestCancelRequest request
    ) {
        lookupService.cancelByReservationCodeAndPhone(
                request.getReservationCode(),
                request.getPhone()
        );

        Map<String, String> result = new LinkedHashMap<>();
        result.put("result", "ok");
        result.put("message", "예약이 취소되었습니다.");

        return ResponseEntity.ok(result);
    }
}