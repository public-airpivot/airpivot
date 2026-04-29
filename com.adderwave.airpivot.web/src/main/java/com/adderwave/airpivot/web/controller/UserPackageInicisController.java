package com.adderwave.airpivot.web.controller;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inicis.std.util.SignatureUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserPackageInicisController {
	
   @Value("${api.user-url}")
   private String userApiUrl;
   
   @Value("${inicis.mid}")
   private String inicisMid;
   
   @Value("${inicis.sign-key}")
   private String inicisSignKey;
   
   private final ObjectMapper objectMapper = new ObjectMapper();
   
   
   @GetMapping("/package-pay/{reservationId}")
   public String packageInicisPayPage(@PathVariable("reservationId") Long reservationId,
                                      HttpSession session,
                                      HttpServletRequest request,
                                      Model model) throws Exception {
       String memberId = resolveMemberId(session);
       Map<String, Object> detail = fetchReservationDetail(reservationId, memberId);
       System.out.println("=== packageInicisPayPage ===");
       System.out.println("reservationId = " + reservationId);
       System.out.println("session memberId = " + memberId);
       System.out.println("detail = " + detail);
       if (detail == null || detail.isEmpty()) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "예약 정보를 찾을 수 없습니다.");
           return "user/package_inicis_result";
       }
       PackageInicisPayDto pay = buildPayDto(detail, reservationId, session, request);
       model.addAttribute("pay", pay);
       return "user/package_inicis_pay";
   }
   
   
   @PostMapping("/package-pay/return")
   public String packageInicisReturn(@RequestParam Map<String, String> params,
                                     HttpSession session,
                                     Model model) throws Exception {
       Long reservationId = extractReservationId(params);
       if (reservationId == null) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", 0L);
           model.addAttribute("message", "예약번호를 해석하지 못했습니다.");
           return "user/package_inicis_result";
       }
       String resultCode = nvl(params.get("resultCode"));
       String resultMsg = nvl(params.get("resultMsg"));
       String memberId = resolveMemberId(session);
       System.out.println("=== packageInicisReturn start ===");
       System.out.println("reservationId = " + reservationId);
       System.out.println("session memberId = " + memberId);
       System.out.println("resultCode = " + resultCode);
       System.out.println("resultMsg = " + resultMsg);
       System.out.println("params = " + params);
       if (!"0000".equals(resultCode)) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "결제가 취소되었거나 실패했습니다. [" + resultMsg + "]");
           return "user/package_inicis_result";
       }
       String authToken = nvl(params.get("authToken"));
       String authUrl = nvl(params.get("authUrl"));
       String netCancelUrl = nvl(params.get("netCancelUrl"));
       String charset = firstNonBlank(params.get("charset"), "UTF-8");
       String idcName = nvl(params.get("idc_name"));
       if (authToken.isBlank() || authUrl.isBlank()) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "인증결과 파라미터가 부족합니다.");
           return "user/package_inicis_result";
       }
       if (!isTrustedAuthUrl(authUrl, idcName)) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "승인요청 URL 검증에 실패했습니다.");
           return "user/package_inicis_result";
       }
       Map<String, String> approvalResult = requestApproval(authUrl, authToken, charset);
       System.out.println("approvalResult = " + approvalResult);
       if (!"0000".equals(nvl(approvalResult.get("resultCode")))) {
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "승인요청 실패: " + nvl(approvalResult.get("resultMsg")));
           return "user/package_inicis_result";
       }
       ConfirmPaymentResult confirmResult = confirmReservationPayment(reservationId, memberId);
       System.out.println("confirmResult.success = " + confirmResult.success());
       System.out.println("confirmResult.statusCode = " + confirmResult.statusCode());
       System.out.println("confirmResult.body = " + confirmResult.body());
       if (!confirmResult.success()) {
           // 내부 확정 호출은 실패했지만 실제 예약 상태가 이미 결제완료면 성공으로 간주
           Map<String, Object> latestView = fetchReservationView(reservationId, memberId);
           String latestStatus = value(latestView, "reservation_status");
           System.out.println("latestView = " + latestView);
           System.out.println("latest reservation_status = " + latestStatus);
           if ("결제완료".equals(latestStatus)) {
               System.out.println("confirm API failed, but reservation is already PAID. Treat as success.");
               model.addAttribute("success", true);
               model.addAttribute("reservationId", reservationId);
               model.addAttribute("message", "결제가 완료되었습니다.");
               return "user/package_inicis_result";
           }
           System.out.println("confirm API failed and reservation is NOT paid. Requesting net cancel.");
           requestNetCancel(netCancelUrl, authToken, charset);
           model.addAttribute("success", false);
           model.addAttribute("reservationId", reservationId);
           model.addAttribute("message", "결제 승인 후 예약 확정에 실패했습니다. 내부 상태를 확인해 주세요.");
           return "user/package_inicis_result";
       }
       model.addAttribute("success", true);
       model.addAttribute("reservationId", reservationId);
       model.addAttribute("message", "결제가 완료되었습니다.");
       return "user/package_inicis_result";
   }
   
   
   @GetMapping("/package-pay/close")
   public String packageInicisClosePage() {
       return "user/package_inicis_close";
   }
   private PackageInicisPayDto buildPayDto(Map<String, Object> detail,
                                           Long reservationId,
                                           HttpSession session,
                                           HttpServletRequest request) throws Exception {
       String reservationCode = firstNonBlank(
               value(detail, "reservation_code"),
               "PKG-" + reservationId
       );
       String price = firstNonBlank(
               value(detail, "total_price"),
               "0"
       );
       String goodName = firstNonBlank(
               value(detail, "product_name"),
               "패키지 상품"
       );
       String buyerName = firstNonBlank(
               value(detail, "reserver_name"),
               "예약자"
       );
       String buyerTel = firstNonBlank(
               value(detail, "reserver_phone"),
               ""
       );
       String buyerEmail = firstNonBlank(
               value(detail, "reserver_email"),
               resolveLoginEmail(session),
               ""
       );
       String timestamp = SignatureUtil.getTimestamp();
       String oid = inicisMid + "_RID_" + reservationId + "_" + timestamp;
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
       PackageInicisPayDto dto = new PackageInicisPayDto();
       dto.setReservationId(reservationId);
       dto.setReservationCode(reservationCode);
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
       dto.setReturnUrl(baseUrl + "/user/package-pay/return");
       dto.setCloseUrl("");
       dto.setGopayMethod("Card");
       return dto;
   }
   
   
   private Map<String, Object> fetchReservationDetail(Long reservationId, String memberId) {
       try {
           return WebClient.create(userApiUrl)
                   .get()
                   .uri(uriBuilder -> {
                       var builder = uriBuilder.path("/package-reservations/{id}");
                       if (memberId != null && !memberId.isBlank()) {
                           builder.queryParam("memberId", memberId);
                       }
                       return builder.build(reservationId);
                   })
                   .retrieve()
                   .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                   .block();
       } catch (Exception e) {
           System.out.println("fetchReservationDetail error = " + e.getMessage());
           return null;
       }
   }
   
   
   private Map<String, Object> fetchReservationView(Long reservationId, String memberId) {
       try {
           return WebClient.create(userApiUrl)
                   .get()
                   .uri(uriBuilder -> {
                       var builder = uriBuilder.path("/package-reservations/{id}/view");
                       if (memberId != null && !memberId.isBlank()) {
                           builder.queryParam("memberId", memberId);
                       }
                       return builder.build(reservationId);
                   })
                   .retrieve()
                   .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                   .block();
       } catch (Exception e) {
           System.out.println("fetchReservationView error = " + e.getMessage());
           return null;
       }
   }
   
   
   private ConfirmPaymentResult confirmReservationPayment(Long reservationId, String memberId) {
       Map<String, Object> body = new LinkedHashMap<>();
       if (memberId != null && !memberId.isBlank()) {
           body.put("memberId", memberId);
       }
       try {
           ResponseEntity<String> response = WebClient.create(userApiUrl)
                   .post()
                   .uri("/package-reservations/{id}/payment", reservationId)
                   .contentType(MediaType.APPLICATION_JSON)
                   .bodyValue(body)
                   .exchangeToMono(clientResponse -> clientResponse.toEntity(String.class))
                   .block();
           int statusCode = response == null ? -1 : response.getStatusCode().value();
           String responseBody = response == null ? "" : nvl(response.getBody());
           System.out.println("confirmPayment status = " + statusCode);
           System.out.println("confirmPayment body = " + responseBody);
           boolean success = response != null && response.getStatusCode().is2xxSuccessful();
           return new ConfirmPaymentResult(success, statusCode, responseBody);
       } catch (Exception e) {
           System.out.println("confirmPayment exception = " + e.getMessage());
           return new ConfirmPaymentResult(false, -1, e.getMessage());
       }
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
           String cancelResponse = postForm(netCancelUrl, form);
           System.out.println("netCancel response = " + cancelResponse);
       } catch (Exception e) {
           System.out.println("netCancel exception = " + e.getMessage());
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
       String[] pairs;
       if (trimmed.contains("&")) {
           pairs = trimmed.split("&");
       } else {
           pairs = trimmed.split("\\r?\\n");
       }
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
   
   
   private Long extractReservationId(Map<String, String> params) {
       String oid = firstNonBlank(
               params.get("orderNumber"),
               params.get("oid"),
               params.get("MOID")
       );
       if (oid == null || oid.isBlank()) return null;
       int start = oid.indexOf("_RID_");
       if (start < 0) return null;
       String sliced = oid.substring(start + 5);
       int end = sliced.indexOf("_");
       String reservationIdText = end > -1 ? sliced.substring(0, end) : sliced;
       try {
           return Long.parseLong(reservationIdText);
       } catch (Exception e) {
           return null;
       }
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
   
   
   private String resolveMemberId(HttpSession session) {
       String fromLoginId = toStr(session.getAttribute("loginId"));
       if (fromLoginId != null && !fromLoginId.isBlank()) {
           return fromLoginId;
       }
       String fromId = toStr(session.getAttribute("id"));
       if (fromId != null && !fromId.isBlank()) {
           return fromId;
       }
       Object loginMember = session.getAttribute("loginMember");
       if (loginMember == null) return null;
       if (loginMember instanceof Map<?, ?> map) {
           return firstNonBlank(
                   mapValue(map, "id"),
                   mapValue(map, "memberId"),
                   mapValue(map, "mid"),
                   mapValue(map, "userId"),
                   mapValue(map, "mId")
           );
       }
       String[] getterNames = { "getId", "getMemberId", "getMid", "getUserId", "getMId" };
       for (String getter : getterNames) {
           String value = invokeGetter(loginMember, getter);
           if (value != null && !value.isBlank()) {
               return value;
           }
       }
       String[] fieldNames = { "id", "memberId", "mid", "userId", "mId" };
       for (String fieldName : fieldNames) {
           String value = readField(loginMember, fieldName);
           if (value != null && !value.isBlank()) {
               return value;
           }
       }
       return null;
   }
   
   
   private String resolveLoginEmail(HttpSession session) {
       String fromLoginEmail = toStr(session.getAttribute("loginEmail"));
       if (fromLoginEmail != null && !fromLoginEmail.isBlank()) {
           return fromLoginEmail;
       }
       String fromEmail = toStr(session.getAttribute("email"));
       if (fromEmail != null && !fromEmail.isBlank()) {
           return fromEmail;
       }
       Object loginMember = session.getAttribute("loginMember");
       if (loginMember == null) return null;
       if (loginMember instanceof Map<?, ?> map) {
           return firstNonBlank(
                   mapValue(map, "email"),
                   mapValue(map, "memberEmail"),
                   mapValue(map, "mail"),
                   mapValue(map, "memail"),
                   mapValue(map, "buyeremail")
           );
       }
       String[] getterNames = { "getEmail", "getMemberEmail", "getMail", "getMemail", "getBuyeremail" };
       for (String getter : getterNames) {
           String value = invokeGetter(loginMember, getter);
           if (value != null && !value.isBlank()) {
               return value;
           }
       }
       String[] fieldNames = { "email", "memberEmail", "mail", "memail", "buyeremail" };
       for (String fieldName : fieldNames) {
           String value = readField(loginMember, fieldName);
           if (value != null && !value.isBlank()) {
               return value;
           }
       }
       return null;
   }
   
   
   private String invokeGetter(Object target, String getterName) {
       try {
           Method method = target.getClass().getMethod(getterName);
           Object value = method.invoke(target);
           return toStr(value);
       } catch (Exception e) {
           return null;
       }
   }
   
   
   private String readField(Object target, String fieldName) {
       try {
           Field field = target.getClass().getDeclaredField(fieldName);
           field.setAccessible(true);
           Object value = field.get(target);
           return toStr(value);
       } catch (Exception e) {
           return null;
       }
   }
   
   
   private String mapValue(Map<?, ?> map, String key) {
       Object value = map.get(key);
       return value == null ? null : String.valueOf(value);
   }
   
   
   private String value(Map<String, Object> map, String key) {
       return map == null || map.get(key) == null ? null : String.valueOf(map.get(key));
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
   
   
   private String toStr(Object value) {
       return value == null ? null : String.valueOf(value);
   }
   
   
   private record ConfirmPaymentResult(boolean success, int statusCode, String body) {}
}
