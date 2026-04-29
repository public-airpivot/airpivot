package com.adderwave.airpivot.user.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${cdn.base-url:}")
    private String cdnBaseUrl;

    public String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("업로드 파일이 비어 있습니다.");
        }

        try {
            File directory = new File(uploadDir);

            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (!created) {
                    throw new RuntimeException("업로드 디렉토리 생성 실패: " + directory.getAbsolutePath());
                }
            }

            if (!directory.isDirectory()) {
                throw new RuntimeException("업로드 경로가 디렉토리가 아닙니다: " + directory.getAbsolutePath());
            }

            if (!directory.canWrite()) {
                throw new RuntimeException("업로드 디렉토리에 쓰기 권한이 없습니다: " + directory.getAbsolutePath());
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                originalFilename = "upload.bin";
            }

            String safeFilename = originalFilename.replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
            String savedFilename = UUID.randomUUID().toString().replace("-", "") + "_" + safeFilename;

            File dest = new File(directory, savedFilename);
            file.transferTo(dest);

            return "/uploads/" + savedFilename;

        } catch (IOException e) {
            throw new RuntimeException("파일 저장 실패: " + e.getMessage(), e);
        }
    }

    /**
     * 히어로 이미지 전용 업로드: webp 자동 변환 + uploads/hero/ 서브디렉토리 저장
     */
    public String saveHeroWebp(MultipartFile file, String tab, String layer) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("업로드 파일이 비어 있습니다.");
        }

        try {
            File heroDir = new File(uploadDir, "hero");

            if (!heroDir.exists()) {
                boolean created = heroDir.mkdirs();
                if (!created) {
                    throw new RuntimeException("hero 디렉토리 생성 실패: " + heroDir.getAbsolutePath());
                }
            }

            if (!heroDir.isDirectory()) {
                throw new RuntimeException("hero 경로가 디렉토리가 아닙니다: " + heroDir.getAbsolutePath());
            }

            if (!heroDir.canWrite()) {
                throw new RuntimeException("hero 디렉토리에 쓰기 권한이 없습니다: " + heroDir.getAbsolutePath());
            }

            BufferedImage src = ImageIO.read(file.getInputStream());
            if (src == null) {
                throw new RuntimeException("이미지를 해석할 수 없습니다. (지원 포맷: jpg/png/gif/webp/bmp)");
            }

            BufferedImage img = capWidth(src, 2400);

            String safeTab = (tab == null || tab.isBlank()) ? "tab" : tab.replaceAll("[^a-zA-Z0-9]", "");
            String safeLayer = (layer == null || layer.isBlank()) ? "layer" : layer.replaceAll("[^a-zA-Z0-9]", "");
            String fname = safeTab + "_" + safeLayer + "_" + System.currentTimeMillis() + ".webp";

            File dest = new File(heroDir, fname);

            if (!writeWebp(img, dest, 0.85f)) {
                throw new RuntimeException("webp 인코더를 찾을 수 없습니다.");
            }

            return "/uploads/hero/" + fname;

        } catch (IOException e) {
            throw new RuntimeException("히어로 이미지 저장 실패: " + e.getMessage(), e);
        }
    }

    private BufferedImage capWidth(BufferedImage src, int maxWidth) {
        int w = src.getWidth();
        if (w <= maxWidth) {
            return src;
        }

        int h = src.getHeight();
        int newH = (int) Math.round(h * (maxWidth / (double) w));

        BufferedImage resized = new BufferedImage(maxWidth, newH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, maxWidth, newH, null);
        g.dispose();

        return resized;
    }

    private boolean writeWebp(BufferedImage img, File dest, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByMIMEType("image/webp");
        if (!writers.hasNext()) {
            return false;
        }

        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(dest)) {
            writer.setOutput(ios);

            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

                String[] types = param.getCompressionTypes();
                if (types != null && types.length > 0) {
                    param.setCompressionType(types[0]);
                }

                param.setCompressionQuality(quality);
            }

            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }

        return true;
    }
}