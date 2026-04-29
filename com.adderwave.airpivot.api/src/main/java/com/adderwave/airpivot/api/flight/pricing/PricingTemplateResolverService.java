package com.adderwave.airpivot.api.flight.pricing;

import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class PricingTemplateResolverService {
	private static final Set<String> KOREA_AIRPORT_CODES = Set.of(
			"ICN", "GMP", "PUS", "CJU", "TAE", "CJJ", "KWJ", "USN", "MWX", "YNY", "RSU", "HIN", "KPO"
			);
	public String resolveTemplate(String businessModel, String depAirport, String arrAirport, int durationMinutes) {
		String model = normalizeBusinessModel(businessModel);
		
		boolean isDomestic = KOREA_AIRPORT_CODES.contains(depAirport) && KOREA_AIRPORT_CODES.contains(arrAirport);
        if (isDomestic) {
            switch (model) {
                case "FSC":
                    return "DOMESTIC_FSC";
                case "LCC":
                    return "DOMESTIC_LCC";
                case "HYBRID":
                    return "DOMESTIC_HYBRID";
                default:
                    return "GLOBAL_STANDARD";
            }
        }
	
        if (durationMinutes <= 180) {
            switch (model) {
                case "FSC":
                    return "SHORT_HAUL_FSC";
                case "LCC":
                    return "SHORT_HAUL_LCC";
                case "HYBRID":
                    return "SHORT_HAUL_HYBRID";
                default:
                    return "GLOBAL_STANDARD";
            }
        }
	
        
        if (durationMinutes <= 360) {
            switch (model) {
                case "FSC":
                    return "MEDIUM_HAUL_FSC";
                case "LCC":
                    return "MEDIUM_HAUL_LCC";
                case "HYBRID":
                    return "MEDIUM_HAUL_HYBRID";
                default:
                    return "GLOBAL_STANDARD";
            }
        }

        switch (model) {
            case "FSC":
                return "LONG_HAUL_FSC";
            case "LCC":
                return "LONG_HAUL_LCC";
            case "HYBRID":
                return "LONG_HAUL_HYBRID";
            default:
                return "GLOBAL_STANDARD";
        }
    }
	
	
	private String normalizeBusinessModel(String businessModel) {
		if(businessModel == null || businessModel.isBlank()) {
			return "UNKNOWN";
		}
		return businessModel.trim().toUpperCase();
	}
}
