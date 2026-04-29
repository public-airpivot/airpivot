package com.adderwave.airpivot.api.flight.inventory;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.schedule.Flight;



@Service
public class FlightInventoryPolicyService {

    private static final Set<String> KOREA_CODES = Set.of(
            "ICN", "GMP", "PUS", "CJU", "TAE", "CJJ", "KWJ", "USN", "MWX", "YNY", "RSU", "HIN", "KPO"
    );

    private static final Set<String> JAPAN_CODES = Set.of(
            "HND", "NRT", "KIX", "FUK", "CTS", "OKA", "NGO", "KOJ", "KMI", "HIJ",
            "KKJ", "SDJ", "TAK", "AOJ", "HKD", "NGS", "OIT", "OKJ", "UKB", "KMQ",
            "MYJ", "ISG", "FSZ", "KMJ", "HSG", "YGJ", "IBR", "TOY", "TKS"
    );

    private static final Set<String> GREATER_CHINA_CODES = Set.of(
            "TPE", "TSA", "KHH", "RMQ", "HKG", "MFM",
            "PEK", "PKX", "PVG", "CAN", "SZX", "TAO", "XIY", "DLC", "TSN", "WUH",
            "FOC", "CGO", "SHE", "XMN", "CKG", "TFU", "WUX", "CGQ", "HRB", "NKG",
            "TNA", "HGH", "WEH", "YNJ", "KMG", "DYG", "KWL", "CSX", "SJW", "JMU",
            "LJG", "YIH", "ENH", "WNZ", "HAK", "YNZ", "YTY", "HFE", "UBN"
    );

    private static final Set<String> SOUTHEAST_ASIA_CODES = Set.of(
            "BKK", "DMK", "SIN", "KUL", "SGN", "HAN", "DAD", "CXR", "PQC", "MNL",
            "CEB", "CRK", "KLO", "TAG", "DPS", "CGK", "RGN", "VTE", "BKI", "CNX",
            "HPH", "SPN", "MDC", "HKT", "BWN", "KTM", "CMB", "BTH"
    );

    private static final Set<String> LONG_HAUL_CODES = Set.of(
            "LHR", "CDG", "FRA", "MUC", "AMS", "MAD", "BCN", "FCO", "ZRH", "VIE",
            "PRG", "IST", "LIS", "WAW", "WRO", "BUD", "HEL", "CPH", "ZAG", "MXP",
            "JFK", "EWR", "IAD", "ATL", "ORD", "DFW", "BOS", "LAX", "SFO", "SEA",
            "LAS", "HNL", "SLC", "DTW", "MSP", "YYZ", "YVR", "YYC", "YUL", "MEX",
            "SYD", "BNE", "AKL",
            "DXB", "DWC", "DOH", "AUH", "ALA", "CIT", "NQZ", "TAS", "ASB", "TBS",
            "EVN", "ADD", "JUB"
    );

    public int resolveDefaultTotalSeats(Flight flight) {
        String dep = normalize(flight.getDepAirportCode());
        String arr = normalize(flight.getArrAirportCode());

        if (isDomestic(dep, arr)) {
            return 15;
        }
        if (JAPAN_CODES.contains(arr) || GREATER_CHINA_CODES.contains(arr)) {
            return 12;
        }
        if (SOUTHEAST_ASIA_CODES.contains(arr)) {
            return 10;
        }
        if (LONG_HAUL_CODES.contains(arr)) {
            return 6;
        }
        return 8;
    }

    private boolean isDomestic(String dep, String arr) {
        return KOREA_CODES.contains(dep) && KOREA_CODES.contains(arr);
    }

    private String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }
}