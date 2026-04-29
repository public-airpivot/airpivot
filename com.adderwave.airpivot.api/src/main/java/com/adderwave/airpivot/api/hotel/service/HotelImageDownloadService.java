package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.entity.HotelImage;
import com.adderwave.airpivot.api.hotel.repository.HotelImageRepository;
import com.adderwave.airpivot.api.hotel.repository.HotelInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelImageDownloadService {

    private final HotelImageRepository hotelImageRepo;
    private final HotelInfoRepository hotelInfoRepo;
    private final TaskProgressHolder progressHolder;

    @Value("${hotelbeds.image-base-url:https://photos.hotelbeds.com/giata/big/}")
    private String imageBaseUrl;

    @Value("${hotel.upload-path:D:/airpivot/uploads/hotel/}")
    private String uploadPath;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    /**
     * DB에 등록된 이미지 중 아직 다운로드 안 된 것들을 CDN에서 다운로드
     */
    /**
     * DB에 등록된 이미지 중 아직 다운로드 안 된 것만 CDN에서 다운로드
     */
    public Map<String, Object> downloadImages() {
        int downloaded = 0, failed = 0;
        List<String> errors = new ArrayList<>();

        // imagePath가 null인 것만 조회 (이미 다운로드된 건 제외)
        List<HotelImage> pending = hotelImageRepo.findByImagePathIsNull();
        log.info("다운로드 대상 이미지: {}개 (imagePath가 없는 것만)", pending.size());

        progressHolder.start("download", pending.size());

        for (HotelImage img : pending) {
            progressHolder.increment("download");
            if (img.getOriginPath() == null || img.getOriginPath().isEmpty()) continue;

            try {
                String localPath = downloadSingleImage(img);
                if (localPath != null) {
                    img.setImagePath(localPath);
                    hotelImageRepo.save(img);
                    downloaded++;
                } else {
                    failed++;
                }
            } catch (Exception e) {
                failed++;
                if (errors.size() < 20) {
                    errors.add("hotel_" + img.getHotelCode() + "/" + img.getOriginPath() + ": " + e.getMessage());
                }
            }

            if (downloaded % 50 == 0 && downloaded > 0) {
                log.info("Downloaded {} images...", downloaded);
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        }

        // 다운로드된 호텔들의 thumbnail 갱신
        if (downloaded > 0) {
            Set<Integer> updatedHotels = new HashSet<>();
            for (HotelImage img : pending) {
                if (img.getImagePath() != null) updatedHotels.add(img.getHotelCode());
            }
            for (int code : updatedHotels) {
                updateThumbnail(code);
            }
            log.info("{}개 호텔 thumbnail 갱신", updatedHotels.size());
        }

        String msg = "다운로드: " + downloaded + " | 실패: " + failed;
        progressHolder.finish("download", msg);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("downloaded", downloaded);
        result.put("pending", pending.size());
        result.put("failed", failed);
        if (!errors.isEmpty()) result.put("errors", errors);
        return result;
    }

    /**
     * 특정 호텔의 이미지만 다운로드
     */
    public Map<String, Object> downloadImagesByHotelCode(int hotelCode) {
        int downloaded = 0, failed = 0;
        List<HotelImage> images = hotelImageRepo.findByHotelCodeOrderByVisualOrder(hotelCode);

        for (HotelImage img : images) {
            if (img.getOriginPath() == null) continue;
            try {
                String localPath = downloadSingleImage(img);
                if (localPath != null) {
                    img.setImagePath(localPath);
                    hotelImageRepo.save(img);
                    downloaded++;
                } else {
                    failed++;
                }
            } catch (Exception e) {
                failed++;
            }
        }

        // thumbnail 갱신 (GEN 첫 번째 이미지의 로컬 경로로)
        if (downloaded > 0) {
            updateThumbnail(hotelCode);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("hotelCode", hotelCode);
        result.put("downloaded", downloaded);
        result.put("failed", failed);
        return result;
    }

    private static final Set<String> WINDOWS_RESERVED = Set.of(
        "CON","PRN","AUX","NUL",
        "COM1","COM2","COM3","COM4","COM5","COM6","COM7","COM8","COM9",
        "LPT1","LPT2","LPT3","LPT4","LPT5","LPT6","LPT7","LPT8","LPT9"
    );

    private String sanitizeFolderName(String name) {
        if (WINDOWS_RESERVED.contains(name.toUpperCase())) return name + "-IMG";
        return name;
    }

    private String downloadSingleImage(HotelImage img) throws IOException {
        String url = imageBaseUrl + img.getOriginPath();
        String imageType = img.getImageType() != null ? img.getImageType() : "GEN";

        // Windows 예약어 폴더명 변환
        String safeHotelCode = sanitizeFolderName(String.valueOf(img.getHotelCode()));
        String safeImageType = sanitizeFolderName(imageType);

        // 저장 디렉토리 생성
        String dirPath = uploadPath + safeHotelCode + "/" + safeImageType + "/";
        Path dir = Path.of(dirPath);
        Files.createDirectories(dir);

        // 파일명 생성
        String fileName;
        if ("HAB".equals(imageType) && img.getRoomCode() != null) {
            fileName = img.getRoomCode().replace(".", "_") + "_" + img.getVisualOrder() + ".jpg";
        } else {
            fileName = img.getVisualOrder() + ".jpg";
        }

        Path filePath = dir.resolve(fileName);

        // 웹 상대경로 (/uploads/hotel/코드/타입/파일명)
        String webPath = "/uploads/hotel/" + safeHotelCode + "/" + safeImageType + "/" + fileName;

        // 이미 존재하면 스킵
        if (Files.exists(filePath)) {
            return webPath;
        }

        // HTTP 다운로드
        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            try (InputStream is = response.body().byteStream()) {
                Files.copy(is, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        return webPath;
    }

    /**
     * 특정 호텔의 이미지 다운로드 후 thumbnail도 갱신
     */
    private void updateThumbnail(int hotelCode) {
        List<HotelImage> images = hotelImageRepo.findByHotelCodeOrderByVisualOrder(hotelCode);
        for (HotelImage img : images) {
            if ("GEN".equals(img.getImageType()) && img.getImagePath() != null && !img.getImagePath().isEmpty()) {
                hotelInfoRepo.findByHotelCode(hotelCode).ifPresent(info -> {
                    info.setThumbnail(img.getImagePath());
                    hotelInfoRepo.save(info);
                });
                return;
            }
        }
    }
}
