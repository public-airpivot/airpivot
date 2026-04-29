package com.adderwave.airpivot.api.hotel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class HotelApiCounterService {

    private static final int DAILY_LIMIT = 50;

    @Value("${hotelbeds.cache-path}")
    private String cachePath;

    private String currentDate = "";
    private final AtomicInteger count = new AtomicInteger(0);

    private String today() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    private Path counterFile() {
        return Paths.get(cachePath, "api_count_" + today() + ".txt");
    }

    private void ensureLoaded() {
        String today = today();
        if (!today.equals(currentDate)) {
            currentDate = today;
            Path file = counterFile();
            if (file.toFile().exists()) {
                try {
                    String val = Files.readString(file).trim();
                    count.set(Integer.parseInt(val));
                } catch (Exception e) {
                    count.set(0);
                }
            } else {
                count.set(0);
            }
        }
    }

    public int increment() {
        ensureLoaded();
        int newCount = count.incrementAndGet();
        try {
            Path dir = Paths.get(cachePath);
            if (!Files.exists(dir)) Files.createDirectories(dir);
            Files.writeString(counterFile(), String.valueOf(newCount));
        } catch (IOException e) {
            System.err.println("[ERROR] 카운터 저장 실패: " + e.getMessage());
        }
        return newCount;
    }

    public int getCount() {
        ensureLoaded();
        return count.get();
    }

    public int getRemaining() {
        return Math.max(0, DAILY_LIMIT - getCount());
    }

    public boolean hasRemaining() {
        return getRemaining() > 0;
    }

    public int getLimit() {
        return DAILY_LIMIT;
    }

    public String getDate() {
        return today();
    }
}
