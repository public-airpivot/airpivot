package com.adderwave.airpivot.user.config;

import com.adderwave.airpivot.user.mapper.ProductDisplayMapper;
import com.adderwave.airpivot.user.mapper.ProductMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductExpirationScheduler {

    private final ProductMapper productMapper;
    private final ProductDisplayMapper productDisplayMapper;

    @Getter
    private List<String> expiredDisplayRemovedNames = new ArrayList<>();

    @PostConstruct
    @Scheduled(cron = "0 0 0 * * *")
    public void runDailyTasks() {
        productMapper.correctFalseExpired();
        productMapper.correctPreStartProducts();
        productMapper.activateReadyProducts();

        List<Long> expiredWithDisplay = productMapper.findExpiredProductIds();
        List<String> removedNames = new ArrayList<>();
        for (Long pid : expiredWithDisplay) {
            String name = productMapper.findProductNameById(pid);
            productDisplayMapper.deleteByProductId(pid);
            if (name != null) removedNames.add(name);
            log.info("기간만료 추천상품 자동 해제: {} (ID:{})", name, pid);
        }
        expiredDisplayRemovedNames = removedNames;

        productMapper.expireOverdueProducts();
        log.info("일일 상품 상태 자동 전환 완료 (잘못된 기간만료 복원, 판매중→판매대기 보정, 판매대기→판매중, 기간만료 마감)");
    }
}
