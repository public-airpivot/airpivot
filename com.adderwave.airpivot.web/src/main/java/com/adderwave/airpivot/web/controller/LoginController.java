package com.adderwave.airpivot.web.controller;
import java.util.HashMap;
import java.util.Map;
import com.adderwave.airpivot.web.config.WebSecurity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/user")
public class LoginController {
   @Value("${api.user-url}")
   private String userApiUrl;

   @GetMapping("/login")
   public String login() {
       return "user/login";
   }
   // 로그인
   @PostMapping("/login")
   @ResponseBody
   public ResponseEntity<Map<String, Object>> loginOk(
           @RequestParam("id") String id,
           @RequestParam("password") String password,
           HttpSession session) {
       Map<String, Object> result = new HashMap<>();
       try {
           Map userInfo = WebClient.create(userApiUrl)
                   .post()
                   .uri("/user/login")
                   .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                   .body(BodyInserters.fromFormData("id", id)
                           .with("password", password))
                   .retrieve()
                   .bodyToMono(Map.class)
                   .block();
           if (userInfo != null) {
               applyLoginSession(session, userInfo);
               result.put("result", "ok");
               result.put("name", pickString(userInfo, "name", "memberName", "mname", "userName"));
               return ResponseEntity.ok(result);
           } else {
               result.put("result", "fail");
               result.put("message", "아이디 또는 비밀번호를 확인하십시오.");
               return ResponseEntity.status(401).body(result);
           }
       } catch (WebClientResponseException.Unauthorized e) {
           result.put("result", "fail");
           result.put("message", "아이디 또는 비밀번호를 확인하십시오.");
           return ResponseEntity.status(401).body(result);
       } catch (Exception e) {
           e.printStackTrace();
           result.put("result", "error");
           result.put("message", "로그인 처리 중 오류가 발생했습니다.");
           return ResponseEntity.status(500).body(result);
       }
   }
   @GetMapping("/logout")
   public String logout(HttpSession session) {
       clearUserSession(session);
       return "redirect:/user/logout-clear";
   }
   @GetMapping("/logout-clear")
   public String logoutClearPage() {
       return "user/logout_clear";
   }
   // 카카오 로그인
   @GetMapping("/kakao/login")
   @ResponseBody
   public String kakaoLogin(@RequestParam(value = "code", required = false) String code,
                            @RequestParam(value = "error", required = false) String error,
                            HttpSession session) {
       if (error != null || code == null) {
           return "<script>window.close();</script>";
       }
       try {
           Map userInfo = WebClient.create(userApiUrl)
                   .get()
                   .uri(uriBuilder -> uriBuilder
                           .path("/user/kakao/login")
                           .queryParam("code", code)
                           .build())
                   .retrieve()
                   .bodyToMono(Map.class)
                   .block();
           if (userInfo != null) {
               applyLoginSession(session, userInfo);
               return "<script>window.opener.location.href='/'; window.close();</script>";
           }
       } catch (Exception e) {
           e.printStackTrace();
       }
       return "<script>alert('카카오 로그인 처리 중 오류가 발생했습니다.'); window.close();</script>";
   }
   // 네이버 로그인
   @GetMapping("/naver/login")
   @ResponseBody
   public String naverLogin(@RequestParam(value = "code", required = false) String code,
                            @RequestParam(value = "state", required = false) String state,
                            @RequestParam(value = "error", required = false) String error,
                            HttpSession session) {
       if (error != null || code == null) {
           return "<script>window.close();</script>";
       }
       try {
           Map userInfo = WebClient.create(userApiUrl)
                   .get()
                   .uri(uriBuilder -> uriBuilder
                           .path("/user/naver/login")
                           .queryParam("code", code)
                           .queryParam("state", state)
                           .build())
                   .retrieve()
                   .bodyToMono(Map.class)
                   .block();
           if (userInfo != null) {
               applyLoginSession(session, userInfo);
               return "<script>window.opener.location.href='/'; window.close();</script>";
           }
       } catch (Exception e) {
           e.printStackTrace();
       }
       return "<script>alert('네이버 로그인 처리 중 오류가 발생했습니다.'); window.close();</script>";
   }
   /**
    * 기존 기능 호환 유지:
    * - loginMember 유지
    * - id, name 유지
    *
    * 추가:
    * - loginId, loginName, loginPhone, loginEmail
    */
   private void applyLoginSession(HttpSession session, Map<?, ?> userInfo) {
       session.setAttribute("loginMember", userInfo);
       String loginId = pickString(userInfo, "id", "memberId", "mid", "userId", "mId");
       String loginName = pickString(userInfo, "name", "memberName", "mname", "userName");
       String loginPhone = pickString(userInfo, "phone", "hp", "tel", "mobile", "mhp", "buyerphone");
       String loginEmail = pickString(userInfo, "email", "memberEmail", "mail", "memail", "buyeremail");
       // 기존 호환용
       session.setAttribute("id", loginId);
       session.setAttribute("name", loginName);
       // 패키지 예약 / 이니시스용 추가 키
       session.setAttribute("loginId", loginId);
       session.setAttribute("loginName", loginName);
       session.setAttribute("loginPhone", loginPhone);
       session.setAttribute("loginEmail", loginEmail);
   }
   /**
    * 사용자 전용 세션 키만 제거한다. admin/master 로그인 상태가 같은 HttpSession 에 공존할 수 있으므로
    * session.invalidate() 로 세션 전체를 무효화하면 다른 사용자의 SecurityContext 까지 날아간다.
    */
   private void clearUserSession(HttpSession session) {
       if (session == null) return;
       for (String key : WebSecurity.USER_SESSION_KEYS) {
           session.removeAttribute(key);
       }
   }
   private String pickString(Map<?, ?> map, String... keys) {
       if (map == null || keys == null) {
           return "";
       }
       for (String key : keys) {
           Object value = map.get(key);
           if (value != null) {
               String str = String.valueOf(value).trim();
               if (!str.isEmpty()) {
                   return str;
               }
           }
       }
       return "";
   }
   @PostMapping("find-id")
   public String findId(@RequestParam("name") String name, @RequestParam("phone") String phone, Model m) {
       String findId = WebClient.create(userApiUrl)
               .post()
               .uri("/user/find/id")
               .body(BodyInserters.fromFormData("name", name)
                       .with("phone", phone))
               .retrieve()
               .bodyToMono(String.class)
               .block();
       m.addAttribute("findId", findId);
       m.addAttribute("search", true);
       m.addAttribute("userName", name);
       m.addAttribute("userPhone", phone);
       return "user/find_id";
   }
   @GetMapping("find-id")
   public String findId(Model m) {
       m.addAttribute("search", false);
       return "user/find_id";
   }
   @PostMapping("find-pw")
   public String findPw(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("phone") String phone, Model m) {
       Integer findUser = WebClient.create(userApiUrl)
               .post()
               .uri("/user/find/user")
               .body(BodyInserters.fromFormData("id", id)
                       .with("name", name)
                       .with("phone", phone))
               .retrieve()
               .bodyToMono(Integer.class)
               .block();
       m.addAttribute("search", true);
       m.addAttribute("findUser", findUser);
       m.addAttribute("userId", id);
       m.addAttribute("userName", name);
       m.addAttribute("userPhone", phone);
       return "user/find_pw";
   }
   @GetMapping("find-pw")
   public String findPw(Model m) {
       m.addAttribute("search", false);
       return "user/find_pw";
   }
   @PostMapping("change-pw")
   @ResponseBody
   public String changePwProcess(@RequestParam("id") String id,
                                 @RequestParam("newPw") String newPw,
                                 @RequestParam("newPw2") String newPw2) {
       if (!newPw.equals(newPw2)) {
           return "<script>"
                   + "alert('비밀번호가 일치하지 않습니다.');"
                   + "location.href='/user/find-pw';"
                   + "</script>";
       }
       try {
           WebClient.create(userApiUrl)
                   .post()
                   .uri("/user/update/pw")
                   .body(BodyInserters.fromFormData("id", id).with("newPw", newPw))
                   .retrieve()
                   .bodyToMono(String.class)
                   .block();
           return "<script>"
                   + "alert('비밀번호가 변경되었습니다.');"
                   + "location.href='/user/login';"
                   + "</script>";
       } catch (Exception e) {
           return "<script>"
                   + "alert('오류가 발생했습니다.');"
                   + "location.href='/user/find-pw';"
                   + "</script>";
       }
   }
}


