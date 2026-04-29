package com.adderwave.airpivot.user.scheduler;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.adderwave.airpivot.user.service.PackageReservationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PackageReservationRecoveryScheduler {

	private final PackageReservationService service;
	
	@Value("${app.package.recovery-fixed-delay-ms:60000}")
	private long fixedDelayMs;
	
	@Scheduled(fixedDelayString = "${app.package.recovery-fixed-delay-ms:60000}")
    public void recoverExpiredReservations() {
        service.recoverExpiredHolds();
	}
}
