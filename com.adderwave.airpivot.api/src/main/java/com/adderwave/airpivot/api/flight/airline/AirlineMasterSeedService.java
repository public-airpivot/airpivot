package com.adderwave.airpivot.api.flight.airline;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.CRC32;

import org.springframework.stereotype.Service;

import com.adderwave.airpivot.api.flight.schedule.FlightRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirlineMasterSeedService {

    private final AirlineMasterRepository masterRepository;
    private final AirlineAliasRepository aliasRepository;
    private final FlightRepository flightRepository;

    @Transactional
    public void seedKnownAirlines() { 
        registerIfAbsent("KOR_KE", "대한항공", "KOREA", "FSC", List.of("대한항공"));
        registerIfAbsent("KOR_OZ", "아시아나항공", "KOREA", "FSC", List.of("아시아나", "아시아나항공"));
        registerIfAbsent("KOR_7C", "제주항공", "KOREA", "LCC", List.of("제주항공"));
        registerIfAbsent("KOR_LJ", "진에어", "KOREA", "LCC", List.of("진에어"));
        registerIfAbsent("KOR_TW", "티웨이항공", "KOREA", "LCC", List.of("티웨이", "티웨이항공"));
        registerIfAbsent("KOR_BX", "에어부산", "KOREA", "LCC", List.of("에어부산"));
        registerIfAbsent("KOR_RS", "에어서울", "KOREA", "LCC", List.of("에어서울"));
        registerIfAbsent("KOR_ZE", "이스타항공", "KOREA", "LCC", List.of("이스타항공"));
        registerIfAbsent("KOR_RF", "에어프레미아", "KOREA", "HYBRID", List.of("에어프레미아"));
        registerIfAbsent("KOR_FL", "파라타항공", "KOREA", "LCC", List.of("파라타항공"));
    }

    @Transactional
    public void syncUnknownAirlinesFromSchedule() { //기존에 알려지지 않은 항공사 명 등록 하는 매서드
        List<String> rawAirlines = flightRepository.findDistinctAirlines();

        for (String raw : rawAirlines) {
            if (raw == null || raw.isBlank()) {
                continue;
            }

            String normalized = raw.trim();

            if (aliasRepository.findByAliasName(normalized).isPresent()) {
                continue;
            }

            if (masterRepository.findByAirlineName(normalized).isPresent()) {
                AirlineMaster master = masterRepository.findByAirlineName(normalized).get();

                AirlineAlias alias = new AirlineAlias();
                alias.setAliasName(normalized);
                alias.setAirlineMaster(master);
                aliasRepository.save(alias);
                continue;
            }

            String autoCode = generateInternalCode(normalized);//master에도 없고 alias도 없을 경우 등록

            AirlineMaster master = new AirlineMaster();
            master.setAirlineCode(autoCode);
            master.setAirlineName(normalized);
            master.setAirlineGroup("UNKNOWN");
            master.setBusinessModel("UNKNOWN");
            master.setActive(true);
            masterRepository.save(master);

            AirlineAlias alias = new AirlineAlias();
            alias.setAliasName(normalized);
            alias.setAirlineMaster(master);
            aliasRepository.save(alias);
        }
    }

    private void registerIfAbsent(
            String airlineCode,
            String airlineName,
            String airlineGroup,
            String businessModel,
            List<String> aliases
    ) {
        AirlineMaster master = masterRepository.findById(airlineCode).orElseGet(() -> {
            AirlineMaster m = new AirlineMaster();
            m.setAirlineCode(airlineCode);
            m.setAirlineName(airlineName);
            m.setAirlineGroup(airlineGroup);
            m.setBusinessModel(businessModel);
            m.setActive(true);
            return masterRepository.save(m);
        });

        for (String aliasName : aliases) {
            String normalized = aliasName.trim();
            if (aliasRepository.findByAliasName(normalized).isEmpty()) {
                AirlineAlias alias = new AirlineAlias();
                alias.setAliasName(normalized);
                alias.setAirlineMaster(master);
                aliasRepository.save(alias);
            }
        }
    }

    private String generateInternalCode(String rawName) {
        CRC32 crc = new CRC32();
        crc.update(rawName.getBytes(StandardCharsets.UTF_8));
        return "AUTO_" + Long.toHexString(crc.getValue()).toUpperCase();
    }
}