package com.adderwave.airpivot.web.controller;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inicis.std.util.SignatureUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserAirInicisController {

    @Value("${api.flight-url:http://localhost:14580}")
    private String flightApiUrl;

    @Value("${inicis.mid}")
    private String inicisMid;

    @Value("${inicis.sign-key}")
    private String inicisSignKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/air-pay/{bookingCode}")
    public String airInicisPayPage(@PathVariable("bookingCode") String bookingCode,
                                   HttpServletRequest request,
                                   Model model) throws Exception {

        AirBookingDetailResponse detail = fetchAirBookingDetail(bookingCode);

        if (detail == null || detail.getBookingCode() == null || detail.getBookingCode().isBlank()) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "예약 정보를 찾을 수 없습니다.");
            return "user/air_inicis_result";
        }

        if (!"HELD".equals(detail.getBookingStatus())) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "현재 예약 상태에서는 결제를 진행할 수 없습니다. 상태: " + detail.getBookingStatus());
            return "user/air_inicis_result";
        }

        AirInicisPayDto pay = buildPayDto(detail, request);
        model.addAttribute("pay", pay);

        return "user/air_inicis_pay";
    }

    @PostMapping("/air-pay/return")
    public String airInicisReturn(@RequestParam Map<String, String> params,
                                  Model model) throws Exception {

        String bookingCode = extractBookingCode(params);
        if (bookingCode == null || bookingCode.isBlank()) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", "");
            model.addAttribute("message", "예약코드를 해석하지 못했습니다.");
            return "user/air_inicis_result";
        }

        String resultCode = nvl(params.get("resultCode"));
        String resultMsg = nvl(params.get("resultMsg"));

        if (!"0000".equals(resultCode)) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "결제가 취소되었거나 실패했습니다. [" + resultMsg + "]");
            return "user/air_inicis_result";
        }

        String authToken = nvl(params.get("authToken"));
        String authUrl = nvl(params.get("authUrl"));
        String netCancelUrl = nvl(params.get("netCancelUrl"));
        String charset = firstNonBlank(params.get("charset"), "UTF-8");
        String idcName = nvl(params.get("idc_name"));

        if (authToken.isBlank() || authUrl.isBlank()) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "인증 결과 파라미터가 부족합니다.");
            return "user/air_inicis_result";
        }

        if (!isTrustedAuthUrl(authUrl, idcName)) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "승인요청 URL 검증에 실패했습니다.");
            return "user/air_inicis_result";
        }

        Map<String, String> approvalResult = requestApproval(authUrl, authToken, charset);
        if (!"0000".equals(nvl(approvalResult.get("resultCode")))) {
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "승인요청 실패: " + nvl(approvalResult.get("resultMsg")));
            return "user/air_inicis_result";
        }

        boolean confirmSuccess = confirmAirBooking(bookingCode);

        if (!confirmSuccess) {
            requestNetCancel(netCancelUrl, authToken, charset);
            model.addAttribute("success", false);
            model.addAttribute("bookingCode", bookingCode);
            model.addAttribute("message", "예약 확정 처리에 실패하여 망취소를 요청했습니다.");
            return "user/air_inicis_result";
        }

        model.addAttribute("success", true);
        model.addAttribute("bookingCode", bookingCode);
        model.addAttribute("message", "결제가 완료되었습니다.");
        return "user/air_inicis_result";
    }

    @GetMapping("/air-pay/close")
    public String airInicisClosePage() {
        return "user/air_inicis_close";
    }

    private AirBookingDetailResponse fetchAirBookingDetail(String bookingCode) {
        return WebClient.create(flightApiUrl)
                .get()
                .uri("/air-bookings/{bookingCode}", bookingCode)
                .retrieve()
                .bodyToMono(AirBookingDetailResponse.class)
                .block();
    }

    private boolean confirmAirBooking(String bookingCode) {
        Boolean result = WebClient.create(flightApiUrl)
                .post()
                .uri("/air-bookings/{bookingCode}/confirm", bookingCode)
                .contentType(MediaType.APPLICATION_JSON)
                .exchangeToMono(response -> response.bodyToMono(String.class)
                        .defaultIfEmpty("")
                        .map(body -> response.statusCode().is2xxSuccessful()))
                .block();

        return Boolean.TRUE.equals(result);
    }

    private AirInicisPayDto buildPayDto(AirBookingDetailResponse detail,
                                        HttpServletRequest request) throws Exception {

        String bookingCode = detail.getBookingCode();
        String price = String.valueOf(detail.getTotalPrice());
        String goodName = buildGoodName(detail);

        String buyerName = firstNonBlank(detail.getBookerName(), "예약자");
        String buyerTel = firstNonBlank(detail.getBookerPhone(), "");
        String buyerEmail = firstNonBlank(detail.getBookerEmail(), "");

        String timestamp = SignatureUtil.getTimestamp();
        String oid = buildOid(bookingCode, timestamp);
        

        Map<String, String> signParam = new HashMap<>();
        signParam.put("oid", oid);
        signParam.put("price", price);
        signParam.put("timestamp", timestamp);
        String signature = SignatureUtil.makeSignature(signParam);

        Map<String, String> verificationParam = new HashMap<>();
        verificationParam.put("oid", oid);
        verificationParam.put("price", price);
        verificationParam.put("signKey", inicisSignKey);
        verificationParam.put("timestamp", timestamp);
        String verification = SignatureUtil.makeSignature(verificationParam);

        String mKey = SignatureUtil.hash(inicisSignKey, "SHA-256");
        String baseUrl = buildBaseUrl(request);

        AirInicisPayDto dto = new AirInicisPayDto();
        dto.setBookingCode(bookingCode);
        dto.setMid(inicisMid);
        dto.setOid(oid);
        dto.setPrice(price);
        dto.setTimestamp(timestamp);
        dto.setSignature(signature);
        dto.setVerification(verification);
        dto.setMKey(mKey);
        dto.setGoodName(goodName);
        dto.setBuyerName(buyerName);
        dto.setBuyerTel(buyerTel);
        dto.setBuyerEmail(buyerEmail);
        dto.setReturnUrl(baseUrl + "/user/air-pay/return");
        dto.setCloseUrl("");
        dto.setGopayMethod("Card");
        return dto;
    }

    private String buildOid(String bookingCode, String timestamp) {
        String oid = inicisMid + "_" + bookingCode + "_" + timestamp;

        if (oid.length() > 40) {
            throw new IllegalStateException("이니시스 oid 길이 제한(40자)을 초과했습니다. oid=" + oid + ", length=" + oid.length());
        }

        return oid;
    }
    
    private String buildGoodName(AirBookingDetailResponse detail) {
        AirBookingSegmentResponse out = detail.getOutboundSegment();
        if (out == null) {
            return "항공 예약";
        }

        String route = out.getDepAirportCode() + "-" + out.getArrAirportCode();
        if ("ROUND_TRIP".equals(detail.getTripType())) {
            return "왕복항공 " + route;
        }
        return "편도항공 " + route;
    }

    private Map<String, String> requestApproval(String authUrl,
                                                String authToken,
                                                String charset) throws Exception {

        String timestamp = SignatureUtil.getTimestamp();

        Map<String, String> signParam = new HashMap<>();
        signParam.put("authToken", authToken);
        signParam.put("timestamp", timestamp);
        String signature = SignatureUtil.makeSignature(signParam);

        Map<String, String> verificationParam = new HashMap<>();
        verificationParam.put("authToken", authToken);
        verificationParam.put("signKey", inicisSignKey);
        verificationParam.put("timestamp", timestamp);
        String verification = SignatureUtil.makeSignature(verificationParam);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("mid", inicisMid);
        form.put("authToken", authToken);
        form.put("timestamp", timestamp);
        form.put("signature", signature);
        form.put("verification", verification);
        form.put("charset", charset);
        form.put("format", "JSON");

        String responseBody = postForm(authUrl, form);
        return parseResponseBody(responseBody);
    }

    private void requestNetCancel(String netCancelUrl,
                                  String authToken,
                                  String charset) {
        try {
            if (netCancelUrl == null || netCancelUrl.isBlank()) {
                return;
            }

            String timestamp = SignatureUtil.getTimestamp();

            Map<String, String> signParam = new HashMap<>();
            signParam.put("authToken", authToken);
            signParam.put("timestamp", timestamp);
            String signature = SignatureUtil.makeSignature(signParam);

            Map<String, String> form = new LinkedHashMap<>();
            form.put("mid", inicisMid);
            form.put("authToken", authToken);
            form.put("timestamp", timestamp);
            form.put("signature", signature);
            form.put("charset", charset);
            form.put("format", "JSON");

            postForm(netCancelUrl, form);
        } catch (Exception ignored) {
        }
    }

    private String postForm(String url, Map<String, String> form) throws IOException, InterruptedException {
        String body = buildFormBody(form);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        return HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .body();
    }

    private Map<String, String> parseResponseBody(String body) throws Exception {
        String trimmed = body == null ? "" : body.trim();

        if (trimmed.startsWith("{")) {
            Map<String, Object> raw = objectMapper.readValue(trimmed, new TypeReference<Map<String, Object>>() {});
            Map<String, String> result = new LinkedHashMap<>();
            raw.forEach((k, v) -> result.put(k, v == null ? "" : String.valueOf(v)));
            return result;
        }

        Map<String, String> result = new LinkedHashMap<>();
        String[] pairs = trimmed.contains("&") ? trimmed.split("&") : trimmed.split("\\r?\\n");

        for (String pair : pairs) {
            if (!pair.contains("=")) continue;
            String[] kv = pair.split("=", 2);
            result.put(kv[0], kv.length > 1 ? kv[1] : "");
        }

        return result;
    }

    private String buildFormBody(Map<String, String> form) {
        StringBuilder sb = new StringBuilder();

        for (Map.Entry<String, String> entry : form.entrySet()) {
            if (sb.length() > 0) sb.append("&");

            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            sb.append("=");
            sb.append(URLEncoder.encode(nvl(entry.getValue()), StandardCharsets.UTF_8));
        }

        return sb.toString();
    }

    private String extractBookingCode(Map<String, String> params) {
        String oid = firstNonBlank(
                params.get("orderNumber"),
                params.get("oid"),
                params.get("MOID")
        );

        if (oid == null || oid.isBlank()) {
            return null;
        }

        String prefix = inicisMid + "_";
        if (!oid.startsWith(prefix)) {
            return null;
        }

        int lastUnderscoreIndex = oid.lastIndexOf("_");
        if (lastUnderscoreIndex <= prefix.length()) {
            return null;
        }

        return oid.substring(prefix.length(), lastUnderscoreIndex);
    }

    private boolean isTrustedAuthUrl(String authUrl, String idcName) {
        try {
            URI uri = URI.create(authUrl);
            String host = Optional.ofNullable(uri.getHost()).orElse("");
            if (!host.endsWith("inicis.com")) {
                return false;
            }
            if (idcName == null || idcName.isBlank()) {
                return true;
            }
            return host.contains(idcName);
        } catch (Exception e) {
            return false;
        }
    }

    private String buildBaseUrl(HttpServletRequest request) {
        int port = request.getServerPort();
        boolean defaultPort = ("http".equalsIgnoreCase(request.getScheme()) && port == 80)
                || ("https".equalsIgnoreCase(request.getScheme()) && port == 443);

        return request.getScheme() + "://"
                + request.getServerName()
                + (defaultPort ? "" : ":" + port)
                + request.getContextPath();
    }

    private String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private String nvl(String value) {
        return value == null ? "" : value;
    }
}