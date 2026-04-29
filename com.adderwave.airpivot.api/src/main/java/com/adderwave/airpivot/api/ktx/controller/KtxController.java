package com.adderwave.airpivot.api.ktx.controller;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.adderwave.airpivot.api.ktx.dto.KtxList;
import com.adderwave.airpivot.api.ktx.dto.KtxMoney;
import com.adderwave.airpivot.api.ktx.dto.KtxReservation;
import com.adderwave.airpivot.api.ktx.entity.KtxBooking;
import com.adderwave.airpivot.api.ktx.entity.KtxSchedule;
import com.adderwave.airpivot.api.ktx.repository.KtxBookingRepository;
import com.adderwave.airpivot.api.ktx.service.KtxService;

@CrossOrigin("*")
@RestController
@RequestMapping("/ktx")
@RequiredArgsConstructor
public class KtxController {

    private final KtxService ks;
    
    @GetMapping("/stations")
    public List<String> getStations() {
        return ks.ktxStations();
    }
    
    @GetMapping("/list")
    public List<KtxSchedule> search(KtxList kldto) {
        return ks.getTrainList(kldto);
    }
    
    // 요금 계산
    @PostMapping("/calculateMoney")
    public ResponseEntity<KtxMoney> calculateMoney(@RequestBody KtxReservation krdto) {
        
        KtxMoney result = ks.calculateMoney(
        		krdto.getFidx(), 
        		krdto.getAdultCount(), 
        		krdto.getChildCount(), 
        		krdto.getInfantCount()
        );
        
        return ResponseEntity.ok(result);
    }
    
    // 예약 요금 검증
    @PostMapping("/reserve")
    public ResponseEntity<Map<String, String>> reserveProcess(@RequestBody KtxBooking krdto) {
        try {
            ks.validateBooking(krdto);
            String saveId = UUID.randomUUID().toString();
            ks.saveTempBooking(saveId, krdto);
            return ResponseEntity.ok(Map.of("nextUrl", "/user/ktx-payment?saveId="+saveId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "서버 처리 중 오류가 발생했습니다."));
        }
    }
    
    // 예약 정보
    @GetMapping("/{saveId}")
    public ResponseEntity<KtxBooking> saveData(@PathVariable("saveId") String saveId) {
    	KtxBooking data = ks.getTempBooking(saveId);
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(data);
    }
    
    // db 저장
    @PostMapping("/complete/{saveId}")
    public ResponseEntity<Map<String, String>> completePayment(@PathVariable("saveId") String saveId,
    		@RequestParam(value = "bid", required = false) String bid) {
    	KtxBooking tempBooking = ks.getTempBooking(saveId);
        if (tempBooking == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "예약이 정상적으로 완료되지 않았습니다."));
        }
        
        if (bid != null) {
            tempBooking.setBid(bid); 
        }

        KtxBooking savedBooking = ks.saveFinalBooking(tempBooking);
        ks.removeTempBooking(saveId);

        return ResponseEntity.ok(Map.of("bresno", savedBooking.getBresno()));
    }
    
    @GetMapping("/booking/{bresno}")
    public ResponseEntity<?> getBookingByBresno(@PathVariable("bresno") String bresno) {
    	try {
            KtxBooking booking = ks.getBookingDetail(bresno);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
    
    // 예매된 좌석
    @GetMapping("/booked-seats")
    public ResponseEntity<List<String>> getBookedSeats(
            @RequestParam("trainNo") String trainNo,
            @RequestParam("date") String date) {
        
        List<String> seats = ks.getBookedSeats(trainNo, date);
        return ResponseEntity.ok(seats);
    }
    
    @PostMapping("/temp-hold")
    public ResponseEntity<?> tempHold(@RequestBody KtxBooking tempBooking) {
        String holdId = "LOCK-" + UUID.randomUUID().toString();
        
        ks.saveTempBooking(holdId, tempBooking);
        
        return ResponseEntity.ok("success");
    }
    
    @GetMapping("/my-bookings")
    public ResponseEntity<List<KtxBooking>> getMyBookings(@RequestParam("bid") String bid) {
        List<KtxBooking> myList = ks.getMyBookings(bid);
        return ResponseEntity.ok(myList);
    }

    @GetMapping("/lookup-guest")
    public ResponseEntity<?> lookupGuest(
            @RequestParam("bresno") String bresno, 
            @RequestParam("btel") String btel) {
        try {
            KtxBooking booking = ks.lookupGuestBooking(bresno, btel);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/find-bresno")
    public ResponseEntity<?> findGuest(
            @RequestParam("bname") String bname,
            @RequestParam("btel") String btel,
            @RequestParam("bemail") String bemail) {
        try {
            List<KtxBooking> list = ks.findGuestBookings(bname, btel, bemail);
            return ResponseEntity.ok(list);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/cancel/{bresno}")
    public ResponseEntity<Void> cancelBooking(@PathVariable("bresno") String bresno) {
        ks.delete(bresno);
        return ResponseEntity.noContent().build();
    }
}
