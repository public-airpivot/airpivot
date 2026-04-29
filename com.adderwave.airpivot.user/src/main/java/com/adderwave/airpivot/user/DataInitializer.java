package com.adderwave.airpivot.user;

import com.adderwave.airpivot.user.dto.Admin;
import com.adderwave.airpivot.user.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AdminMapper adminMapper;
    private final PasswordEncoder encoder;

    @Value("${master.init-password}")
    private String masterInitPassword;

    @Override
    public void run(String... args) {
        // 전산 담당자(마스터) 계정만 자동 생성
        // 관리자(admin) 계정은 마스터 페이지에서 직접 등록
        if (adminMapper.findById("master") == null) {
            Admin master = new Admin();
            master.setAid("master");
            master.setApw(encoder.encode(masterInitPassword));
            master.setAname("전산담당자");
            master.setArole("MASTER");
            master.setPasswordChanged("N");
            adminMapper.insert(master);
        }
    }
}
