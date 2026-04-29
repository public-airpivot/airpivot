package com.adderwave.airpivot.api.flight.airport;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlightAirportService {

    private final FlightRepository flightRepository;

    private static final Map<String, String> AIRPORT_NAME_MAP = new LinkedHashMap<>();

    static {
        // ===== 국내 공항 =====
        AIRPORT_NAME_MAP.put("ICN", "인천");
        AIRPORT_NAME_MAP.put("GMP", "김포");
        AIRPORT_NAME_MAP.put("PUS", "김해");
        AIRPORT_NAME_MAP.put("CJU", "제주");
        AIRPORT_NAME_MAP.put("TAE", "대구");
        AIRPORT_NAME_MAP.put("CJJ", "청주");
        AIRPORT_NAME_MAP.put("KWJ", "광주");
        AIRPORT_NAME_MAP.put("USN", "울산");
        AIRPORT_NAME_MAP.put("MWX", "무안");
        AIRPORT_NAME_MAP.put("YNY", "양양");
        AIRPORT_NAME_MAP.put("RSU", "여수");
        AIRPORT_NAME_MAP.put("HIN", "사천");
        AIRPORT_NAME_MAP.put("KPO", "포항");

        // ===== 일본 =====
        AIRPORT_NAME_MAP.put("HND", "도쿄(하네다)");
        AIRPORT_NAME_MAP.put("NRT", "도쿄(나리타)");
        AIRPORT_NAME_MAP.put("KIX", "오사카(간사이)");
        AIRPORT_NAME_MAP.put("FUK", "후쿠오카");
        AIRPORT_NAME_MAP.put("CTS", "삿포로");
        AIRPORT_NAME_MAP.put("OKA", "오키나와");
        AIRPORT_NAME_MAP.put("NGO", "나고야");
        AIRPORT_NAME_MAP.put("KOJ", "가고시마");
        AIRPORT_NAME_MAP.put("KMI", "미야자키");
        AIRPORT_NAME_MAP.put("HIJ", "히로시마");
        AIRPORT_NAME_MAP.put("KKJ", "기타큐슈");
        AIRPORT_NAME_MAP.put("SDJ", "센다이");
        AIRPORT_NAME_MAP.put("TAK", "다카마쓰");
        AIRPORT_NAME_MAP.put("AOJ", "아오모리");
        AIRPORT_NAME_MAP.put("HKD", "하코다테");
        AIRPORT_NAME_MAP.put("NGS", "나가사키");
        AIRPORT_NAME_MAP.put("OIT", "오이타");
        AIRPORT_NAME_MAP.put("OKJ", "오카야마");
        AIRPORT_NAME_MAP.put("UKB", "고베");
        AIRPORT_NAME_MAP.put("KMQ", "고마쓰");
        AIRPORT_NAME_MAP.put("MYJ", "마쓰야마");
        AIRPORT_NAME_MAP.put("ISG", "이시가키");
        AIRPORT_NAME_MAP.put("FSZ", "시즈오카");
        AIRPORT_NAME_MAP.put("KMJ", "구마모토");
        AIRPORT_NAME_MAP.put("HSG", "사가");
        AIRPORT_NAME_MAP.put("YGJ", "요나고");
        AIRPORT_NAME_MAP.put("IBR", "이바라키");
        AIRPORT_NAME_MAP.put("TOY", "도야마");
        AIRPORT_NAME_MAP.put("TKS", "도쿠시마");

        // ===== 대만 / 홍콩 / 마카오 =====
        AIRPORT_NAME_MAP.put("TPE", "타이베이");
        AIRPORT_NAME_MAP.put("TSA", "타이베이(쑹산)");
        AIRPORT_NAME_MAP.put("KHH", "가오슝");
        AIRPORT_NAME_MAP.put("RMQ", "타이중");
        AIRPORT_NAME_MAP.put("HKG", "홍콩");
        AIRPORT_NAME_MAP.put("MFM", "마카오");

        // ===== 중국 =====
        AIRPORT_NAME_MAP.put("PEK", "베이징");
        AIRPORT_NAME_MAP.put("PKX", "베이징(다싱)");
        AIRPORT_NAME_MAP.put("PVG", "상하이(푸둥)");
        AIRPORT_NAME_MAP.put("CAN", "광저우");
        AIRPORT_NAME_MAP.put("SZX", "선전");
        AIRPORT_NAME_MAP.put("TAO", "칭다오");
        AIRPORT_NAME_MAP.put("XIY", "시안");
        AIRPORT_NAME_MAP.put("DLC", "다롄");
        AIRPORT_NAME_MAP.put("TSN", "톈진");
        AIRPORT_NAME_MAP.put("WUH", "우한");
        AIRPORT_NAME_MAP.put("FOC", "푸저우");
        AIRPORT_NAME_MAP.put("CGO", "정저우");
        AIRPORT_NAME_MAP.put("SHE", "선양");
        AIRPORT_NAME_MAP.put("XMN", "샤먼");
        AIRPORT_NAME_MAP.put("CKG", "충칭");
        AIRPORT_NAME_MAP.put("TFU", "청두");
        AIRPORT_NAME_MAP.put("WUX", "우시");
        AIRPORT_NAME_MAP.put("CGQ", "창춘");
        AIRPORT_NAME_MAP.put("HRB", "하얼빈");
        AIRPORT_NAME_MAP.put("NKG", "난징");
        AIRPORT_NAME_MAP.put("TNA", "지난");
        AIRPORT_NAME_MAP.put("HGH", "항저우");
        AIRPORT_NAME_MAP.put("WEH", "웨이하이");
        AIRPORT_NAME_MAP.put("YNJ", "옌지");
        AIRPORT_NAME_MAP.put("KMG", "쿤밍");
        AIRPORT_NAME_MAP.put("DYG", "장자제");
        AIRPORT_NAME_MAP.put("KWL", "구이린");
        AIRPORT_NAME_MAP.put("CSX", "창사");
        AIRPORT_NAME_MAP.put("SJW", "스자좡");
        AIRPORT_NAME_MAP.put("JMU", "자무쓰");
        AIRPORT_NAME_MAP.put("LJG", "리장");
        AIRPORT_NAME_MAP.put("YIH", "이창");
        AIRPORT_NAME_MAP.put("ENH", "언스");
        AIRPORT_NAME_MAP.put("WNZ", "원저우");
        AIRPORT_NAME_MAP.put("HAK", "하이커우");
        AIRPORT_NAME_MAP.put("YNZ", "옌청");
        AIRPORT_NAME_MAP.put("YTY", "양저우");
        AIRPORT_NAME_MAP.put("HFE", "허페이");
        AIRPORT_NAME_MAP.put("UBN", "울란바토르");

        // ===== 동남아 =====
        AIRPORT_NAME_MAP.put("BKK", "방콕");
        AIRPORT_NAME_MAP.put("DMK", "방콕(돈므앙)");
        AIRPORT_NAME_MAP.put("SIN", "싱가포르");
        AIRPORT_NAME_MAP.put("KUL", "쿠알라룸푸르");
        AIRPORT_NAME_MAP.put("SGN", "호치민");
        AIRPORT_NAME_MAP.put("HAN", "하노이");
        AIRPORT_NAME_MAP.put("DAD", "다낭");
        AIRPORT_NAME_MAP.put("CXR", "나트랑");
        AIRPORT_NAME_MAP.put("PQC", "푸꾸옥");
        AIRPORT_NAME_MAP.put("MNL", "마닐라");
        AIRPORT_NAME_MAP.put("CEB", "세부");
        AIRPORT_NAME_MAP.put("CRK", "클라크");
        AIRPORT_NAME_MAP.put("KLO", "칼리보");
        AIRPORT_NAME_MAP.put("TAG", "타그빌라란");
        AIRPORT_NAME_MAP.put("DPS", "발리");
        AIRPORT_NAME_MAP.put("CGK", "자카르타");
        AIRPORT_NAME_MAP.put("RGN", "양곤");
        AIRPORT_NAME_MAP.put("VTE", "비엔티안");
        AIRPORT_NAME_MAP.put("BKI", "코타키나발루");
        AIRPORT_NAME_MAP.put("CNX", "치앙마이");
        AIRPORT_NAME_MAP.put("HPH", "하이퐁");
        AIRPORT_NAME_MAP.put("SPN", "사이판");
        AIRPORT_NAME_MAP.put("MDC", "마나도");
        AIRPORT_NAME_MAP.put("HKT", "푸껫");
        AIRPORT_NAME_MAP.put("BWN", "브루나이");
        AIRPORT_NAME_MAP.put("KTM", "카트만두");
        AIRPORT_NAME_MAP.put("CMB", "콜롬보");
        AIRPORT_NAME_MAP.put("BTH", "바탐");

        // ===== 중동 / 중앙아시아 =====
        AIRPORT_NAME_MAP.put("DXB", "두바이");
        AIRPORT_NAME_MAP.put("DWC", "두바이(알막툼)");
        AIRPORT_NAME_MAP.put("DOH", "도하");
        AIRPORT_NAME_MAP.put("AUH", "아부다비");
        AIRPORT_NAME_MAP.put("ALA", "알마티");
        AIRPORT_NAME_MAP.put("CIT", "심켄트");
        AIRPORT_NAME_MAP.put("NQZ", "아스타나");
        AIRPORT_NAME_MAP.put("TAS", "타슈켄트");
        AIRPORT_NAME_MAP.put("ASB", "아시가바트");
        AIRPORT_NAME_MAP.put("TBS", "트빌리시");
        AIRPORT_NAME_MAP.put("EVN", "예레반");
        AIRPORT_NAME_MAP.put("ADD", "아디스아바바");
        AIRPORT_NAME_MAP.put("JUB", "주바");

        // ===== 유럽 =====
        AIRPORT_NAME_MAP.put("LHR", "런던");
        AIRPORT_NAME_MAP.put("CDG", "파리");
        AIRPORT_NAME_MAP.put("FRA", "프랑크푸르트");
        AIRPORT_NAME_MAP.put("MUC", "뮌헨");
        AIRPORT_NAME_MAP.put("AMS", "암스테르담");
        AIRPORT_NAME_MAP.put("MAD", "마드리드");
        AIRPORT_NAME_MAP.put("BCN", "바르셀로나");
        AIRPORT_NAME_MAP.put("FCO", "로마");
        AIRPORT_NAME_MAP.put("ZRH", "취리히");
        AIRPORT_NAME_MAP.put("VIE", "비엔나");
        AIRPORT_NAME_MAP.put("PRG", "프라하");
        AIRPORT_NAME_MAP.put("IST", "이스탄불");
        AIRPORT_NAME_MAP.put("LIS", "리스본");
        AIRPORT_NAME_MAP.put("WAW", "바르샤바");
        AIRPORT_NAME_MAP.put("WRO", "브로츠와프");
        AIRPORT_NAME_MAP.put("BUD", "부다페스트");
        AIRPORT_NAME_MAP.put("HEL", "헬싱키");
        AIRPORT_NAME_MAP.put("CPH", "코펜하겐");
        AIRPORT_NAME_MAP.put("ZAG", "자그레브");
        AIRPORT_NAME_MAP.put("MXP", "밀라노");

        // ===== 북미 =====
        AIRPORT_NAME_MAP.put("JFK", "뉴욕");
        AIRPORT_NAME_MAP.put("EWR", "뉴어크");
        AIRPORT_NAME_MAP.put("IAD", "워싱턴");
        AIRPORT_NAME_MAP.put("ATL", "애틀랜타");
        AIRPORT_NAME_MAP.put("ORD", "시카고");
        AIRPORT_NAME_MAP.put("DFW", "댈러스");
        AIRPORT_NAME_MAP.put("BOS", "보스턴");
        AIRPORT_NAME_MAP.put("LAX", "로스앤젤레스");
        AIRPORT_NAME_MAP.put("SFO", "샌프란시스코");
        AIRPORT_NAME_MAP.put("SEA", "시애틀");
        AIRPORT_NAME_MAP.put("LAS", "라스베이거스");
        AIRPORT_NAME_MAP.put("HNL", "호놀룰루");
        AIRPORT_NAME_MAP.put("SLC", "솔트레이크시티");
        AIRPORT_NAME_MAP.put("DTW", "디트로이트");
        AIRPORT_NAME_MAP.put("MSP", "미니애폴리스");
        AIRPORT_NAME_MAP.put("YYZ", "토론토");
        AIRPORT_NAME_MAP.put("YVR", "밴쿠버");
        AIRPORT_NAME_MAP.put("YYC", "캘거리");
        AIRPORT_NAME_MAP.put("YUL", "몬트리올");
        AIRPORT_NAME_MAP.put("MEX", "멕시코시티");

        // ===== 대양주 =====
        AIRPORT_NAME_MAP.put("SYD", "시드니");
        AIRPORT_NAME_MAP.put("BNE", "브리즈번");
        AIRPORT_NAME_MAP.put("AKL", "오클랜드");
    }

    private static final Set<String> KOREA_DEPARTURE_CODES = Set.of(
            "ICN", "GMP", "PUS", "CJU", "TAE", "CJJ", "KWJ", "USN", "MWX", "YNY", "RSU", "HIN", "KPO"
    );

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

    private static final Set<String> EUROPE_CODES = Set.of(
            "LHR", "CDG", "FRA", "MUC", "AMS", "MAD", "BCN", "FCO", "ZRH", "VIE",
            "PRG", "IST", "LIS", "WAW", "WRO", "BUD", "HEL", "CPH", "ZAG", "MXP"
    );

    private static final Set<String> AMERICA_CODES = Set.of(
            "JFK", "EWR", "IAD", "ATL", "ORD", "DFW", "BOS", "LAX", "SFO", "SEA",
            "LAS", "HNL", "SLC", "DTW", "MSP", "YYZ", "YVR", "YYC", "YUL", "MEX"
    );

    private static final Set<String> OCEANIA_CODES = Set.of(
            "SYD", "BNE", "AKL"
    );

    private static final Set<String> MIDDLE_EAST_CENTRAL_ASIA_CODES = Set.of(
            "DXB", "DWC", "DOH", "AUH", "ALA", "CIT", "NQZ", "TAS", "ASB", "TBS",
            "EVN", "ADD", "JUB"
    );

    private static final List<String> REGION_ORDER = List.of(
            "domestic",
            "japan",
            "greater_china",
            "southeast_asia",
            "europe",
            "america",
            "oceania",
            "middle_east_central_asia",
            "other"
    );

    public List<AirportOptionDto> getDepartureAirports() {
        List<String> codes = flightRepository.findDistinctDepartureCodes(KOREA_DEPARTURE_CODES);
        List<AirportOptionDto> result = new ArrayList<>();

        for (String code : codes) {
            result.add(new AirportOptionDto(code, resolveAirportName(code)));
        }

        return result;
    }

    public List<AirportOptionDto> getArrivalAirports(String dep) {
        List<String> codes = flightRepository.findDistinctArrivalCodesByDeparture(dep);
        List<AirportOptionDto> result = new ArrayList<>();

        for (String code : codes) {
            result.add(new AirportOptionDto(code, resolveAirportName(code)));
        }

        return result;
    }

    public List<AirportGroupDto> getGroupedDepartureAirports() {
        List<String> codes = flightRepository.findDistinctDepartureCodes(KOREA_DEPARTURE_CODES);
        return buildGroupedAirports(codes);
    }

    public List<AirportGroupDto> getGroupedArrivalAirports(String dep) {
        List<String> codes = flightRepository.findDistinctArrivalCodesByDeparture(dep);
        return buildGroupedAirports(codes);
    }

    private List<AirportGroupDto> buildGroupedAirports(List<String> codes) {
        Map<String, List<AirportOptionDto>> grouped = new LinkedHashMap<>();
        for (String regionCode : REGION_ORDER) {
            grouped.put(regionCode, new ArrayList<>());
        }

        Set<String> dedup = new LinkedHashSet<>(codes);
        for (String code : dedup) {
            String regionCode = resolveRegionCode(code);
            grouped.computeIfAbsent(regionCode, key -> new ArrayList<>())
                    .add(new AirportOptionDto(code, resolveAirportName(code)));
        }

        List<AirportGroupDto> result = new ArrayList<>();
        for (String regionCode : REGION_ORDER) {
            List<AirportOptionDto> airports = grouped.get(regionCode);
            if (airports != null && !airports.isEmpty()) {
                result.add(new AirportGroupDto(regionCode, resolveRegionName(regionCode), airports));
            }
        }

        return result;
    }

    private String resolveAirportName(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }

        String normalized = code.trim().toUpperCase();
        return AIRPORT_NAME_MAP.getOrDefault(normalized, normalized + " 공항");
    }

    private String resolveRegionCode(String code) {
        if (code == null || code.isBlank()) {
            return "other";
        }

        String normalized = code.trim().toUpperCase();

        if (KOREA_CODES.contains(normalized)) {
            return "domestic";
        }
        if (JAPAN_CODES.contains(normalized)) {
            return "japan";
        }
        if (GREATER_CHINA_CODES.contains(normalized)) {
            return "greater_china";
        }
        if (SOUTHEAST_ASIA_CODES.contains(normalized)) {
            return "southeast_asia";
        }
        if (EUROPE_CODES.contains(normalized)) {
            return "europe";
        }
        if (AMERICA_CODES.contains(normalized)) {
            return "america";
        }
        if (OCEANIA_CODES.contains(normalized)) {
            return "oceania";
        }
        if (MIDDLE_EAST_CENTRAL_ASIA_CODES.contains(normalized)) {
            return "middle_east_central_asia";
        }

        return "other";
    }

    private String resolveRegionName(String regionCode) {
        return switch (regionCode) {
            case "domestic" -> "국내";
            case "japan" -> "일본";
            case "greater_china" -> "중화권";
            case "southeast_asia" -> "동남아";
            case "europe" -> "유럽";
            case "america" -> "미주";
            case "oceania" -> "대양주";
            case "middle_east_central_asia" -> "중동/중앙아시아";
            default -> "기타";
        };
    }
}