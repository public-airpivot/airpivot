package com.adderwave.airpivot.api.flight.fare;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.airline.AirlineMaster;
import com.adderwave.airpivot.api.flight.airline.AirlineResolveService;
import com.adderwave.airpivot.api.flight.pricing.PricingTemplateResolverService;
import com.adderwave.airpivot.api.flight.route.RouteMaster;
import com.adderwave.airpivot.api.flight.route.RouteMasterRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AutoRouteFareBatchService {

    private final FlightPricingBatchRepository batchRepository;
    private final AirlineResolveService airlineResolveService;
    private final RouteFareRepository routeFareRepository;
    private final RouteMasterRepository routeMasterRepository;
    private final PricingTemplateResolverService pricingTemplateResolverService;

    @Transactional
    public int syncMissingRouteFares() {
        List<MissingRouteFareProjection> rows = batchRepository.findDistinctRouteAirlineWithAvgDuration();
        
      
        
        int inserted = 0;

        for (MissingRouteFareProjection row : rows) {
            Optional<AirlineMaster> resolved = airlineResolveService.resolve(row.getRawAirlineName());
            if (resolved.isEmpty()) {
                continue;
            }

            
            AirlineMaster airlineMaster = resolved.get();
            String canonicalAirlineName = airlineMaster.getAirlineName();

          
            boolean exists = routeFareRepository
                    .findByDepAirportAndArrAirportAndAirlineName(
                            row.getDepAirportCode(),
                            row.getArrAirportCode(),
                            canonicalAirlineName
                    )
                    .isPresent();

            if (exists) {
                continue;
            }

            int durationMinutes = resolveDuration(
                    row.getDepAirportCode(),
                    row.getArrAirportCode(),
                    row.getAvgDurationMinutes()
            );

            String finalTemplate = pricingTemplateResolverService.resolveTemplate(
                    airlineMaster.getBusinessModel(),
                    row.getDepAirportCode(),
                    row.getArrAirportCode(),
                    durationMinutes
            );

            int estimatedBaseFare = estimateBaseFare(durationMinutes, finalTemplate);
            
            
            
            RouteFare routeFare = new RouteFare();
            routeFare.setDepAirport(row.getDepAirportCode());
            routeFare.setArrAirport(row.getArrAirportCode());
            routeFare.setAirlineName(canonicalAirlineName);
            routeFare.setBaseFare(estimatedBaseFare);

            routeFareRepository.save(routeFare);
            inserted++;
        }

        return inserted;
    }

   
    private int resolveDuration(String dep, String arr, Integer avgDurationMinutes) {
        return routeMasterRepository.findByDepAirportAndArrAirport(dep, arr)
                .filter(route -> route.getDurationMinutes() != null && route.getDurationMinutes() > 0)
                .map(RouteMaster::getDurationMinutes)
                .orElseGet(() -> {
                    if (avgDurationMinutes != null && avgDurationMinutes > 0) {
                        return avgDurationMinutes;
                    }
                    return 120;
                });
    }
    
    
    private int estimateBaseFare(int durationMinutes, String pricingTemplate) {
        double base;

        switch (pricingTemplate) {
            case "DOMESTIC_FSC":
                base = 55000 + (durationMinutes * 600);
                break;
            case "DOMESTIC_LCC":
                base = 35000 + (durationMinutes * 350);
                break;
            case "DOMESTIC_HYBRID":
                base = 45000 + (durationMinutes * 500);
                break;

            case "SHORT_HAUL_FSC":
                base = 90000 + (durationMinutes * 900);
                break;
            case "SHORT_HAUL_LCC":
                base = 60000 + (durationMinutes * 550);
                break;
            case "SHORT_HAUL_HYBRID":
                base = 75000 + (durationMinutes * 700);
                break;

            case "MEDIUM_HAUL_FSC":
                base = 180000 + (durationMinutes * 1000);
                break;
            case "MEDIUM_HAUL_LCC":
                base = 120000 + (durationMinutes * 700);
                break;
            case "MEDIUM_HAUL_HYBRID":
                base = 150000 + (durationMinutes * 850);
                break;

            case "LONG_HAUL_FSC":
                base = 450000 + (durationMinutes * 1200);
                break;
            case "LONG_HAUL_LCC":
                base = 320000 + (durationMinutes * 900);
                break;
            case "LONG_HAUL_HYBRID":
                base = 380000 + (durationMinutes * 1050);
                break;

            case "GLOBAL_STANDARD":
            default:
                base = 120000 + (durationMinutes * 800);
                break;
        }

        return ((int) Math.round(base / 1000.0)) * 1000;
    }
}