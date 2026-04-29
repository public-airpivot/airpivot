package com.adderwave.airpivot.api.hotel.config;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class RegionMapping {

    public static final String EUROPE = "유럽";
    public static final String ASIA_PACIFIC = "아시아·태평양";
    public static final String AMERICAS = "미주";
    public static final String AFRICA_MIDDLE_EAST = "아프리카·중동";

    // 수집 API용 region key (영문)
    public static final String KEY_EUROPE = "europe";
    public static final String KEY_ASIA_PACIFIC = "asia_pacific";
    public static final String KEY_AMERICAS = "americas";
    public static final String KEY_AFRICA_MIDEAST = "africa_mideast";

    private static final Map<String, String> COUNTRY_TO_REGION = new LinkedHashMap<>();
    private static final Map<String, String> COUNTRY_TO_REGION_KEY = new LinkedHashMap<>();
    private static final Map<String, String> COUNTRY_NAME_KO = new LinkedHashMap<>();
    private static final Map<String, String> ACCOMMODATION_TAG = new LinkedHashMap<>();
    private static final List<String> REGION_ORDER = List.of(EUROPE, ASIA_PACIFIC, AMERICAS, AFRICA_MIDDLE_EAST);
    private static final List<String> REGION_KEY_ORDER = List.of(KEY_EUROPE, KEY_ASIA_PACIFIC, KEY_AMERICAS, KEY_AFRICA_MIDEAST);
    private static final Map<String, String> REGION_KEY_TO_NAME = Map.of(
        KEY_EUROPE, EUROPE, KEY_ASIA_PACIFIC, ASIA_PACIFIC, KEY_AMERICAS, AMERICAS, KEY_AFRICA_MIDEAST, AFRICA_MIDDLE_EAST
    );

    static {
        // === 유럽 ===
        mapAll("AD", EUROPE, KEY_EUROPE, "안도라");
        mapAll("AL", EUROPE, KEY_EUROPE, "알바니아");
        mapAll("AT", EUROPE, KEY_EUROPE, "오스트리아");
        mapAll("BA", EUROPE, KEY_EUROPE, "보스니아");
        mapAll("BE", EUROPE, KEY_EUROPE, "벨기에");
        mapAll("BG", EUROPE, KEY_EUROPE, "불가리아");
        mapAll("BY", EUROPE, KEY_EUROPE, "벨라루스");
        mapAll("CH", EUROPE, KEY_EUROPE, "스위스");
        mapAll("CY", EUROPE, KEY_EUROPE, "키프로스");
        mapAll("CZ", EUROPE, KEY_EUROPE, "체코");
        mapAll("DE", EUROPE, KEY_EUROPE, "독일");
        mapAll("DK", EUROPE, KEY_EUROPE, "덴마크");
        mapAll("EE", EUROPE, KEY_EUROPE, "에스토니아");
        mapAll("ES", EUROPE, KEY_EUROPE, "스페인");
        mapAll("FI", EUROPE, KEY_EUROPE, "핀란드");
        mapAll("FO", EUROPE, KEY_EUROPE, "페로제도");
        mapAll("FR", EUROPE, KEY_EUROPE, "프랑스");
        mapAll("GB", EUROPE, KEY_EUROPE, "영국");
        mapAll("UK", EUROPE, KEY_EUROPE, "영국");
        mapAll("GE", EUROPE, KEY_EUROPE, "조지아");
        mapAll("GI", EUROPE, KEY_EUROPE, "지브롤터");
        mapAll("GL", EUROPE, KEY_EUROPE, "그린란드");
        mapAll("GR", EUROPE, KEY_EUROPE, "그리스");
        mapAll("HR", EUROPE, KEY_EUROPE, "크로아티아");
        mapAll("HU", EUROPE, KEY_EUROPE, "헝가리");
        mapAll("IE", EUROPE, KEY_EUROPE, "아일랜드");
        mapAll("IS", EUROPE, KEY_EUROPE, "아이슬란드");
        mapAll("IT", EUROPE, KEY_EUROPE, "이탈리아");
        mapAll("LI", EUROPE, KEY_EUROPE, "리히텐슈타인");
        mapAll("LT", EUROPE, KEY_EUROPE, "리투아니아");
        mapAll("LU", EUROPE, KEY_EUROPE, "룩셈부르크");
        mapAll("LV", EUROPE, KEY_EUROPE, "라트비아");
        mapAll("MC", EUROPE, KEY_EUROPE, "모나코");
        mapAll("MD", EUROPE, KEY_EUROPE, "몰도바");
        mapAll("ME", EUROPE, KEY_EUROPE, "몬테네그로");
        mapAll("MK", EUROPE, KEY_EUROPE, "북마케도니아");
        mapAll("MT", EUROPE, KEY_EUROPE, "몰타");
        mapAll("NL", EUROPE, KEY_EUROPE, "네덜란드");
        mapAll("NO", EUROPE, KEY_EUROPE, "노르웨이");
        mapAll("NY", EUROPE, KEY_EUROPE, "북키프로스");
        mapAll("PL", EUROPE, KEY_EUROPE, "폴란드");
        mapAll("PT", EUROPE, KEY_EUROPE, "포르투갈");
        mapAll("RO", EUROPE, KEY_EUROPE, "루마니아");
        mapAll("RS", EUROPE, KEY_EUROPE, "세르비아");
        mapAll("RU", EUROPE, KEY_EUROPE, "러시아");
        mapAll("SE", EUROPE, KEY_EUROPE, "스웨덴");
        mapAll("SI", EUROPE, KEY_EUROPE, "슬로베니아");
        mapAll("SK", EUROPE, KEY_EUROPE, "슬로바키아");
        mapAll("SM", EUROPE, KEY_EUROPE, "산마리노");
        mapAll("TR", EUROPE, KEY_EUROPE, "튀르키예");
        mapAll("UA", EUROPE, KEY_EUROPE, "우크라이나");
        mapAll("VA", EUROPE, KEY_EUROPE, "바티칸");
        mapAll("XK", EUROPE, KEY_EUROPE, "코소보");

        // === 아시아·태평양 ===
        mapAll("AF", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "아프가니스탄");
        mapAll("AM", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "아르메니아");
        mapAll("AS", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "아메리칸사모아");
        mapAll("AU", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "호주");
        mapAll("AZ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "아제르바이잔");
        mapAll("BD", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "방글라데시");
        mapAll("BN", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "브루나이");
        mapAll("BT", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "부탄");
        mapAll("CK", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "쿡제도");
        mapAll("CN", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "중국");
        mapAll("FJ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "피지");
        mapAll("GU", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "괌");
        mapAll("HK", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "홍콩");
        mapAll("ID", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "인도네시아");
        mapAll("IN", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "인도");
        mapAll("JP", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "일본");
        mapAll("KG", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "키르기스스탄");
        mapAll("KH", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "캄보디아");
        mapAll("KR", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "한국");
        mapAll("KZ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "카자흐스탄");
        mapAll("LA", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "라오스");
        mapAll("LK", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "스리랑카");
        mapAll("MM", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "미얀마");
        mapAll("MN", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "몽골");
        mapAll("MO", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "마카오");
        mapAll("MP", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "사이판");
        mapAll("MV", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "몰디브");
        mapAll("MY", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "말레이시아");
        mapAll("NC", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "뉴칼레도니아");
        mapAll("NP", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "네팔");
        mapAll("NU", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "니우에");
        mapAll("NZ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "뉴질랜드");
        mapAll("PF", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "프랑스령폴리네시아");
        mapAll("PG", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "파푸아뉴기니");
        mapAll("PH", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "필리핀");
        mapAll("PK", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "파키스탄");
        mapAll("PW", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "팔라우");
        mapAll("SB", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "솔로몬제도");
        mapAll("SG", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "싱가포르");
        mapAll("TH", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "태국");
        mapAll("TJ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "타지키스탄");
        mapAll("TL", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "동티모르");
        mapAll("TM", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "투르크메니스탄");
        mapAll("TO", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "통가");
        mapAll("TW", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "대만");
        mapAll("UZ", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "우즈베키스탄");
        mapAll("VN", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "베트남");
        mapAll("VU", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "바누아투");
        mapAll("WS", ASIA_PACIFIC, KEY_ASIA_PACIFIC, "사모아");

        // === 미주 ===
        mapAll("AG", AMERICAS, KEY_AMERICAS, "앤티가바부다");
        mapAll("AI", AMERICAS, KEY_AMERICAS, "앵귈라");
        mapAll("AR", AMERICAS, KEY_AMERICAS, "아르헨티나");
        mapAll("AW", AMERICAS, KEY_AMERICAS, "아루바");
        mapAll("BB", AMERICAS, KEY_AMERICAS, "바베이도스");
        mapAll("BK", AMERICAS, KEY_AMERICAS, "보네르");
        mapAll("BL", AMERICAS, KEY_AMERICAS, "생바르텔레미");
        mapAll("BM", AMERICAS, KEY_AMERICAS, "버뮤다");
        mapAll("BO", AMERICAS, KEY_AMERICAS, "볼리비아");
        mapAll("BR", AMERICAS, KEY_AMERICAS, "브라질");
        mapAll("BS", AMERICAS, KEY_AMERICAS, "바하마");
        mapAll("BZ", AMERICAS, KEY_AMERICAS, "벨리즈");
        mapAll("C0", AMERICAS, KEY_AMERICAS, "퀴라소");
        mapAll("CA", AMERICAS, KEY_AMERICAS, "캐나다");
        mapAll("CL", AMERICAS, KEY_AMERICAS, "칠레");
        mapAll("CO", AMERICAS, KEY_AMERICAS, "콜롬비아");
        mapAll("CR", AMERICAS, KEY_AMERICAS, "코스타리카");
        mapAll("CU", AMERICAS, KEY_AMERICAS, "쿠바");
        mapAll("CW", AMERICAS, KEY_AMERICAS, "퀴라소");
        mapAll("DM", AMERICAS, KEY_AMERICAS, "도미니카");
        mapAll("DO", AMERICAS, KEY_AMERICAS, "도미니카공화국");
        mapAll("EC", AMERICAS, KEY_AMERICAS, "에콰도르");
        mapAll("GD", AMERICAS, KEY_AMERICAS, "그레나다");
        mapAll("GF", AMERICAS, KEY_AMERICAS, "프랑스령기아나");
        mapAll("GP", AMERICAS, KEY_AMERICAS, "과들루프");
        mapAll("GT", AMERICAS, KEY_AMERICAS, "과테말라");
        mapAll("GY", AMERICAS, KEY_AMERICAS, "가이아나");
        mapAll("HN", AMERICAS, KEY_AMERICAS, "온두라스");
        mapAll("HT", AMERICAS, KEY_AMERICAS, "아이티");
        mapAll("JM", AMERICAS, KEY_AMERICAS, "자메이카");
        mapAll("KN", AMERICAS, KEY_AMERICAS, "세인트키츠네비스");
        mapAll("KV", AMERICAS, KEY_AMERICAS, "세인트키츠");
        mapAll("KY", AMERICAS, KEY_AMERICAS, "케이맨제도");
        mapAll("LC", AMERICAS, KEY_AMERICAS, "세인트루시아");
        mapAll("MQ", AMERICAS, KEY_AMERICAS, "마르티니크");
        mapAll("MX", AMERICAS, KEY_AMERICAS, "멕시코");
        mapAll("NI", AMERICAS, KEY_AMERICAS, "니카라과");
        mapAll("PA", AMERICAS, KEY_AMERICAS, "파나마");
        mapAll("PE", AMERICAS, KEY_AMERICAS, "페루");
        mapAll("PR", AMERICAS, KEY_AMERICAS, "푸에르토리코");
        mapAll("PY", AMERICAS, KEY_AMERICAS, "파라과이");
        mapAll("SF", AMERICAS, KEY_AMERICAS, "신트마르턴");
        mapAll("SR", AMERICAS, KEY_AMERICAS, "수리남");
        mapAll("SV", AMERICAS, KEY_AMERICAS, "엘살바도르");
        mapAll("TC", AMERICAS, KEY_AMERICAS, "터크스케이커스");
        mapAll("TT", AMERICAS, KEY_AMERICAS, "트리니다드토바고");
        mapAll("US", AMERICAS, KEY_AMERICAS, "미국");
        mapAll("UY", AMERICAS, KEY_AMERICAS, "우루과이");
        mapAll("VC", AMERICAS, KEY_AMERICAS, "세인트빈센트");
        mapAll("VE", AMERICAS, KEY_AMERICAS, "베네수엘라");
        mapAll("VG", AMERICAS, KEY_AMERICAS, "영국령버진아일랜드");
        mapAll("VI", AMERICAS, KEY_AMERICAS, "미국령버진아일랜드");

        // === 아프리카·중동 ===
        // 중동
        mapAll("AE", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "아랍에미리트");
        mapAll("BH", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "바레인");
        mapAll("IL", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "이스라엘");
        mapAll("IQ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "이라크");
        mapAll("IR", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "이란");
        mapAll("JO", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "요르단");
        mapAll("KW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "쿠웨이트");
        mapAll("LB", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "레바논");
        mapAll("OM", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "오만");
        mapAll("PS", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "팔레스타인");
        mapAll("QA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "카타르");
        mapAll("SA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "사우디아라비아");
        mapAll("SY", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "시리아");
        mapAll("YE", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "예멘");
        // 아프리카
        mapAll("AO", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "앙골라");
        mapAll("BF", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "부르키나파소");
        mapAll("BI", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "부룬디");
        mapAll("BJ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "베냉");
        mapAll("BW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "보츠와나");
        mapAll("CD", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "콩고민주공화국");
        mapAll("CF", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "중앙아프리카");
        mapAll("CG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "콩고");
        mapAll("CI", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "코트디부아르");
        mapAll("CM", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "카메룬");
        mapAll("CV", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "카보베르데");
        mapAll("DJ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "지부티");
        mapAll("DZ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "알제리");
        mapAll("EG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "이집트");
        mapAll("ER", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "에리트레아");
        mapAll("ET", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "에티오피아");
        mapAll("GA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "가봉");
        mapAll("GH", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "가나");
        mapAll("GM", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "감비아");
        mapAll("GN", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "기니");
        mapAll("GQ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "적도기니");
        mapAll("GW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "기니비사우");
        mapAll("KE", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "케냐");
        mapAll("KM", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "코모로");
        mapAll("LR", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "라이베리아");
        mapAll("LS", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "레소토");
        mapAll("LY", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "리비아");
        mapAll("MA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "모로코");
        mapAll("MG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "마다가스카르");
        mapAll("ML", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "말리");
        mapAll("MR", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "모리타니");
        mapAll("MU", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "모리셔스");
        mapAll("MW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "말라위");
        mapAll("MZ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "모잠비크");
        mapAll("NA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "나미비아");
        mapAll("NE", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "니제르");
        mapAll("NG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "나이지리아");
        mapAll("RE", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "레위니옹");
        mapAll("RW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "르완다");
        mapAll("SC", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "세이셸");
        mapAll("SD", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "수단");
        mapAll("SH", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "세인트헬레나");
        mapAll("SL", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "시에라리온");
        mapAll("SN", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "세네갈");
        mapAll("SO", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "소말리아");
        mapAll("SS", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "남수단");
        mapAll("ST", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "상투메프린시페");
        mapAll("SZ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "에스와티니");
        mapAll("TD", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "차드");
        mapAll("TG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "토고");
        mapAll("TN", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "튀니지");
        mapAll("TZ", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "탄자니아");
        mapAll("UG", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "우간다");
        mapAll("YT", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "마요트");
        mapAll("ZA", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "남아프리카");
        mapAll("ZM", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "잠비아");
        mapAll("ZW", AFRICA_MIDDLE_EAST, KEY_AFRICA_MIDEAST, "짐바브웨");

        // 숙소 유형 매핑
        ACCOMMODATION_TAG.put("H", "호텔");
        ACCOMMODATION_TAG.put("W", "리조트");
        ACCOMMODATION_TAG.put("A", "아파트먼트");
        ACCOMMODATION_TAG.put("P", "아파트먼트");
        ACCOMMODATION_TAG.put("N", "아파트먼트");
        ACCOMMODATION_TAG.put("Q", "부티크");
        ACCOMMODATION_TAG.put("S", "게스트하우스");
        ACCOMMODATION_TAG.put("K", "게스트하우스");
        ACCOMMODATION_TAG.put("G", "게스트하우스");
        ACCOMMODATION_TAG.put("E", "게스트하우스");
    }

    private static void mapAll(String code, String region, String regionKey, String nameKo) {
        COUNTRY_TO_REGION.put(code, region);
        COUNTRY_TO_REGION_KEY.put(code, regionKey);
        COUNTRY_NAME_KO.put(code, nameKo);
    }

    public String getRegion(String countryCode) {
        return COUNTRY_TO_REGION.getOrDefault(countryCode, ASIA_PACIFIC);
    }

    public String getRegionKey(String countryCode) {
        return COUNTRY_TO_REGION_KEY.getOrDefault(countryCode, KEY_ASIA_PACIFIC);
    }

    public String getCountryNameKo(String countryCode) {
        return COUNTRY_NAME_KO.getOrDefault(countryCode, countryCode);
    }

    public String getAccommodationTag(String typeCode) {
        return ACCOMMODATION_TAG.getOrDefault(typeCode, "호텔");
    }

    public List<String> getRegionOrder() {
        return REGION_ORDER;
    }

    public List<String> getRegionKeyOrder() {
        return REGION_KEY_ORDER;
    }

    public String getRegionName(String regionKey) {
        return REGION_KEY_TO_NAME.getOrDefault(regionKey, regionKey);
    }

    public List<String> getCountriesByRegion(String region) {
        List<String> result = new ArrayList<>();
        COUNTRY_TO_REGION.forEach((code, r) -> {
            if (r.equals(region)) result.add(code);
        });
        return result;
    }

    public Map<String, String> getAllCountryNames() {
        return Collections.unmodifiableMap(COUNTRY_NAME_KO);
    }

    public int parseStarRating(String categoryCode) {
        if (categoryCode == null) return 0;
        if (categoryCode.startsWith("5")) return 5;
        if (categoryCode.startsWith("4")) return 4;
        if (categoryCode.startsWith("3")) return 3;
        if (categoryCode.startsWith("2")) return 2;
        if (categoryCode.startsWith("1")) return 1;
        if (categoryCode.contains("5")) return 5;
        if (categoryCode.contains("4")) return 4;
        if (categoryCode.contains("3")) return 3;
        if (categoryCode.contains("2")) return 2;
        return 0;
    }
}
