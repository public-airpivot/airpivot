package com.adderwave.airpivot.api.flight.pricing;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.flight.airline.AirlineMaster;
import com.adderwave.airpivot.api.flight.airline.AirlineMasterRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MarginPolicyTemplateService {

    private final AirlineMasterRepository airlineMasterRepository;

    private final MarginPolicyRepository marginPolicyRepository;

    @Transactional
    public int syncMissingPolicies() {

        List<AirlineMaster> airlines = airlineMasterRepository.findAll();
        int inserted = 0;
        

        for (AirlineMaster airline : airlines) {
    
            if (marginPolicyRepository.findById(airline.getAirlineName()).isPresent()) {
                continue;
            }
            
    
            MarginPolicy policy = createTemplate(airline);
            marginPolicyRepository.save(policy);
            inserted++;
        }

        return inserted;
    }
  
    private MarginPolicy createTemplate(AirlineMaster airline) {

        MarginPolicy policy = new MarginPolicy();
        policy.setAirlineName(airline.getAirlineName());
        policy.setPeakMonths("01,02,07,08,12");
        policy.setSpecialMarginsJson("[]");

       
        String businessModel = normalizeBusinessModel(airline.getBusinessModel());

        switch (businessModel) {
            case "FSC":
                policy.setOffMon(6.0);
                policy.setOffTueThu(6.0);
                policy.setOffFriSat(12.0);
                policy.setOffSun(9.0);
                policy.setPeakMon(14.0);
                policy.setPeakTueThu(14.0);
                policy.setPeakFriSat(22.0);
                policy.setPeakSun(18.0);
                policy.setChildDiscount(20.0);
                policy.setInfantDiscount(90.0);
                break;

            case "LCC":
                policy.setOffMon(8.0);
                policy.setOffTueThu(8.0);
                policy.setOffFriSat(16.0);
                policy.setOffSun(12.0);
                policy.setPeakMon(18.0);
                policy.setPeakTueThu(18.0);
                policy.setPeakFriSat(28.0);
                policy.setPeakSun(22.0);
                policy.setChildDiscount(15.0);
                policy.setInfantDiscount(90.0);
                break;

            case "HYBRID":
                policy.setOffMon(7.0);
                policy.setOffTueThu(7.0);
                policy.setOffFriSat(14.0);
                policy.setOffSun(11.0);
                policy.setPeakMon(16.0);
                policy.setPeakTueThu(16.0);
                policy.setPeakFriSat(24.0);
                policy.setPeakSun(20.0);
                policy.setChildDiscount(18.0);
                policy.setInfantDiscount(90.0);
                break;

            case "REGIONAL":
                policy.setOffMon(6.0);
                policy.setOffTueThu(6.0);
                policy.setOffFriSat(11.0);
                policy.setOffSun(9.0);
                policy.setPeakMon(13.0);
                policy.setPeakTueThu(13.0);
                policy.setPeakFriSat(20.0);
                policy.setPeakSun(17.0);
                policy.setChildDiscount(20.0);
                policy.setInfantDiscount(90.0);
                break;

            case "CHARTER":
                policy.setOffMon(10.0);
                policy.setOffTueThu(10.0);
                policy.setOffFriSat(18.0);
                policy.setOffSun(15.0);
                policy.setPeakMon(20.0);
                policy.setPeakTueThu(20.0);
                policy.setPeakFriSat(30.0);
                policy.setPeakSun(25.0);
                policy.setChildDiscount(10.0);
                policy.setInfantDiscount(90.0);
                break;

            case "UNKNOWN":
            default:
                policy.setOffMon(8.0);
                policy.setOffTueThu(8.0);
                policy.setOffFriSat(15.0);
                policy.setOffSun(12.0);
                policy.setPeakMon(18.0);
                policy.setPeakTueThu(18.0);
                policy.setPeakFriSat(25.0);
                policy.setPeakSun(20.0);
                policy.setChildDiscount(15.0);
                policy.setInfantDiscount(90.0);
                break;
        }

        return policy;
    }

    private String normalizeBusinessModel(String value) {
        if (value == null || value.isBlank()) {
            return "UNKNOWN";
        }
        return value.trim().toUpperCase();
    }
}