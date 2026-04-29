package com.adderwave.airpivot.api.ktx.service;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.ktx.dto.KtxList;
import com.adderwave.airpivot.api.ktx.dto.KtxMoney;
import com.adderwave.airpivot.api.ktx.entity.Ktx;
import com.adderwave.airpivot.api.ktx.entity.KtxBooking;
import com.adderwave.airpivot.api.ktx.entity.KtxSchedule;
import com.adderwave.airpivot.api.ktx.repository.KtxBookingRepository;
import com.adderwave.airpivot.api.ktx.repository.KtxRepository;
import com.adderwave.airpivot.api.ktx.repository.KtxScheduleRepository;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
public class KtxService {
	
	private final StringRedisTemplate redisTemplate;
    
    @Value("${app.ktx.redis-key-prefix:hold:ktx:}")
    private String redisKeyPrefix;
	
	private final Map<String, KtxBooking> tempSavedBookings = new ConcurrentHashMap<>();
	private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	
	private final KtxRepository kr;
	private final KtxScheduleRepository ksr;
	private final KtxBookingRepository kbr;
	
    public List<String> ktxStations() {
        return kr.ktxStation();
    }
    
    public List<KtxSchedule> getTrainList(KtxList kldto) {
        return ksr.findByFidx_FstartAndFidx_Fend(
            kldto.getStart(), 
            kldto.getEnd()
        );
    }
    
    // 요금 계산
    public KtxMoney calculateMoney(int fidx, int adultCount, int childCount, int infantCount) {

        Ktx fare = kr.findById(fidx).orElseThrow(() -> new IllegalArgumentException("요금 정보를 찾을 수 없습니다."));

        int fstandard = (fare.getFstandard() != null) ? fare.getFstandard() : 0;
        int fspecial = (fare.getFspecial() != null) ? fare.getFspecial() : 0;
        int fsuperior = (fare.getFsuperior() != null) ? fare.getFsuperior() : 0;

        int totalPeople = adultCount + childCount + infantCount;

        double standardBaseTotal = 0;
        standardBaseTotal += fstandard * adultCount;
        standardBaseTotal += fstandard * 0.5 * childCount;
        standardBaseTotal += fstandard * 0.25 * infantCount;

        int totalStandard = floorToHundreds((int) standardBaseTotal);

        int specialSurcharge = fspecial - fstandard;
        int totalSpecial = totalStandard + (specialSurcharge * totalPeople);

        int superiorSurcharge = fsuperior - fstandard;
        int totalSuperior = totalStandard + (superiorSurcharge * totalPeople);

        int totalFreeSeat = floorToHundreds((int) (standardBaseTotal * 0.95));

        return KtxMoney.builder()
                .totalStandard(totalStandard)
                .totalSpecial(totalSpecial)
                .totalSuperior(totalSuperior)
                .totalFreeSeat(totalFreeSeat)
                .build();
    }

    private int floorToHundreds(int amount) {
        return (amount / 100) * 100;
    }
    
    public void validateBooking(KtxBooking krdto) {
        checkRoute(krdto); // 노선
        checkSeats(krdto); // 좌석
        checkPrice(krdto); // 결제
    }

    private void checkRoute(KtxBooking krdto) {
        if (krdto.getBstart().equals(krdto.getBend())) {
            throw new IllegalArgumentException("출발역과 도착역이 같을 수 없습니다.");
        }
    }

    private void checkSeats(KtxBooking krdto) {
        validateSeatRule(krdto.getBseatclass(), krdto.getBseat());
        
        if ("round".equals(krdto.getTripType())) {
            validateSeatRule(krdto.getBreturnseatclass(), krdto.getBreturnseat());
        }
    }

    private void validateSeatRule(String seatClass, String seats) {
        if (seats == null || seats.isEmpty()) return;

        if ("자유석".equals(seatClass) && seats.contains("호차")) {
            throw new IllegalArgumentException("자유석은 좌석을 지정할 수 없습니다.");
        }
        if ("특실".equals(seatClass) && !(seats.contains("2호차") || seats.contains("3호차") || seats.contains("4호차") || seats.contains("5호차"))) {
            throw new IllegalArgumentException("특실은 2~5호차만 가능합니다.");
        }
        if ("우등실".equals(seatClass) && !seats.contains("1호차")) {
            throw new IllegalArgumentException("우등실은 1호차만 가능합니다.");
        }
    }

    private void checkPrice(KtxBooking krdto) {
        KtxSchedule goSchedule = ksr.findFirstByStrainnoAndFidx_FstartAndFidx_Fend(
                krdto.getBtrainno(), krdto.getBstart(), krdto.getBend()
        ).orElseThrow(() -> new IllegalArgumentException("가는 편 기차 정보를 찾을 수 없습니다."));
        
        int goFidx = goSchedule.getFidx().getFidx(); 
        int realTotal = getTargetPrice(krdto.getBseatclass(), goFidx, krdto); 

        if ("round".equals(krdto.getBtraintype())) {
            KtxSchedule returnSchedule = ksr.findFirstByStrainnoAndFidx_FstartAndFidx_Fend(
                    krdto.getBreturntrainno(), krdto.getBend(), krdto.getBstart()
            ).orElseThrow(() -> new IllegalArgumentException("오는 편 기차 정보를 찾을 수 없습니다."));
            
            int returnFidx = returnSchedule.getFidx().getFidx();
            realTotal += getTargetPrice(krdto.getBreturnseatclass(), returnFidx, krdto); 
        }

        if (krdto.getBpay() != realTotal) {
            throw new IllegalArgumentException("결제 금액이 일치하지 않습니다. (비정상적인 접근)");
        }
    }
    	
    private int getTargetPrice(String seatClass, Integer fidx, KtxBooking krdto) {
    	KtxMoney money = calculateMoney(fidx, krdto.getBadult(), krdto.getBchild(), krdto.getBinfant());
        
        switch(seatClass) {
            case "특실": return money.getTotalSpecial();
            case "우등실": return money.getTotalSuperior();
            case "자유석": return money.getTotalFreeSeat();
            default: return money.getTotalStandard();
        }
    }
    
    // 예약번호 (랜덤 8자리) 생성
    public String generateBresno() {
        Random random = new Random();
        int number = 10000000 + random.nextInt(90000000);
        String num = "KTX-" + number;
        return String.valueOf(num);
    }
    
    // db insert
    @Transactional
    public KtxBooking saveFinalBooking(KtxBooking tbdto) {
        tbdto.setBresno(generateBresno());
        return kbr.save(tbdto);
    }
    
    public KtxBooking getBookingDetail(String bresno) {
        return kbr.findByBresno(bresno).orElseThrow(() -> new IllegalArgumentException("해당 예약 번호의 내역이 없습니다."));
    }

    public List<KtxBooking> getMyBookings(String bid) {
        return kbr.findByBidOrderByBgodateDesc(bid);
    }
    
    public KtxBooking lookupGuestBooking(String bresno, String btel) {
        return kbr.findByBresnoAndBtel(bresno, btel).orElseThrow(() -> new IllegalArgumentException("입력하신 정보와 일치하는 예약이 없습니다."));
    }
    
    public List<KtxBooking> findGuestBookings(String bname, String btel, String bemail) {
        List<KtxBooking> klist = kbr.findByBnameAndBtelAndBemailOrderByBgodateDesc(bname, btel, bemail);
        if(klist.isEmpty()) {
            throw new IllegalArgumentException("입력하신 정보와 일치하는 예약 내역이 없습니다.");
        }
        return klist;
    }
    
    public List<String> getBookedSeats(String trainNo, String date) {
    	List<KtxBooking> goBookings = kbr.findByBtrainnoAndBgodate(trainNo, date);
        List<KtxBooking> allBookings = kbr.findAll(); 
        List<String> bookedSeats = new ArrayList<>();
        
        for (KtxBooking b : goBookings) {
            if (b.getBseat() != null) {
                for (String s : b.getBseat().split(",")) {
                    bookedSeats.add(s.trim());
                }
            }
        }

        for (KtxBooking b : allBookings) {
            if ("round".equals(b.getBtraintype()) && 
                date.equals(b.getBreturndate()) && 
                trainNo.equals(b.getBreturntrainno())) {
                
                if (b.getBreturnseat() != null) {
                    for (String s : b.getBreturnseat().split(",")) {
                        bookedSeats.add(s.trim());
                    }
                }
            }
        }
        
        for (KtxBooking b : tempSavedBookings.values()) {
            if (trainNo.equals(b.getBtrainno()) && date.equals(b.getBgodate()) && b.getBseat() != null) {
                for (String s : b.getBseat().split(",")) {
                    bookedSeats.add(s.trim());
                }
            }
            if ("round".equals(b.getTripType()) && 
                trainNo.equals(b.getBreturntrainno()) && 
                date.equals(b.getBreturndate()) && 
                b.getBreturnseat() != null) {
                
                for (String s : b.getBreturnseat().split(",")) {
                    bookedSeats.add(s.trim());
                }
            }
        }

        return bookedSeats.stream().distinct().toList();
    }
    
    public void saveTempBooking(String saveId, KtxBooking booking) {
    	tempSavedBookings.put(saveId, booking);
        
        redisTemplate.opsForValue().set(
            redisKeyPrefix + saveId, 
            "PENDING", 
            5, 
            TimeUnit.MINUTES
        );
        
        scheduler.schedule(() -> {
            autoCancelByExpiration(saveId);
        }, 5, TimeUnit.MINUTES);
    }

    public KtxBooking getTempBooking(String saveId) {
        return tempSavedBookings.get(saveId);
    }

    public void removeTempBooking(String saveId) {
        tempSavedBookings.remove(saveId);
    }

    public void autoCancelByExpiration(String saveId) {
        tempSavedBookings.remove(saveId);
    }
    
    // 예약 삭제
    @Transactional
    public void delete(String bresno) {
        kbr.deleteByBresno(bresno);
    }
}