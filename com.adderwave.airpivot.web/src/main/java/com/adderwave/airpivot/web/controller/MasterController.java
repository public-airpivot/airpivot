package com.adderwave.airpivot.web.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import com.adderwave.airpivot.web.config.WebSecurity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
public class MasterController {

    @Value("${api.user-url}")
    private String userApiUrl;

    @GetMapping("/master/login")
    public String login() {
        return "master/master_login";
    }

    @PostMapping("/master/loginok")
    public String loginok(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          HttpSession session) {
        try {
            Map<String, Object> result = WebClient.create(userApiUrl)
                    .post()
                    .uri("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("username", username, "password", password))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                String role = (String) result.get("role");
                if (!"MASTER".equals(role)) {
                    return "redirect:/master/login?error=role";
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(username, null,
                                List.of(new SimpleGrantedAuthority("ROLE_MASTER")));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                session.setAttribute(WebSecurity.MASTER_SECURITY_CONTEXT_KEY,
                        SecurityContextHolder.getContext());
                session.setAttribute("masterUser", username);

                // 초기 비밀번호 미변경 시 강제 변경 페이지로
                String passwordChanged = (String) result.get("passwordChanged");
                session.setAttribute("masterPasswordChanged", passwordChanged);
                if (!"Y".equals(passwordChanged)) {
                    return "redirect:/master/change-password?init=true";
                }

                return "redirect:/master/index";
            }
        } catch (Exception e) {
            // 401 로그인 실패
        }
        return "redirect:/master/login?error";
    }

    @GetMapping("/master/index")
    public String index(Model model, HttpSession session) {
        // 비밀번호 미변경 상태면 강제 이동
        if (isPasswordNotChanged(session)) {
            return "redirect:/master/change-password?init=true";
        }

        try {
            List<Map<String, Object>> admins = WebClient.create(userApiUrl)
                    .get()
                    .uri("/admins")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                    .block();
            model.addAttribute("admins", admins);
        } catch (Exception e) {
            model.addAttribute("admins", List.of());
        }
        return "master/master_index";
    }

    @GetMapping("/master/products")
    public String productManagement(@RequestParam(value = "tab", required = false, defaultValue = "active") String tab,
                                    @RequestParam(value = "categoryId", required = false) Long categoryId,
                                    @RequestParam(value = "keyword", required = false) String keyword,
                                    @RequestParam(value = "sort", required = false, defaultValue = "updated") String sort,
                                    Model model, HttpSession session) {
        if (isPasswordNotChanged(session)) {
            return "redirect:/master/change-password?init=true";
        }

        boolean deletedOnly = "deleted".equals(tab);
        model.addAttribute("currentMasterMenu", "products");
        model.addAttribute("currentTab", deletedOnly ? "deleted" : "active");
        model.addAttribute("currentCategoryId", categoryId);
        model.addAttribute("searchKeyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("currentSort", normalizeMasterSort(sort));

        try {
            model.addAttribute("categories", fetchProductCategories());
            List<Map<String, Object>> products = fetchMasterProducts(deletedOnly, categoryId, keyword, sort);
            model.addAttribute("products", products);
        } catch (Exception e) {
            model.addAttribute("categories", List.of());
            model.addAttribute("products", List.of());
            model.addAttribute("error", "상품 목록을 불러오지 못했습니다.");
        }
        return "master/master_product";
    }

    @GetMapping("/master/change-password")
    public String changePassword(@RequestParam(value = "init", required = false) String init,
                                 Model model, HttpSession session) {
        boolean initMode = "true".equals(init);
        if (initMode && !isPasswordNotChanged(session)) {
            return "redirect:/master/index";
        }
        model.addAttribute("isInit", initMode);
        return "master/master_change_password";
    }

    @PostMapping("/master/change-password")
    public String changePasswordSubmit(@RequestParam(value = "currentPassword", required = false) String currentPassword,
                                       @RequestParam("newPassword") String newPassword,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       @RequestParam(value = "isInit", required = false) String isInit,
                                       HttpSession session, RedirectAttributes ra) {
        if (!newPassword.equals(confirmPassword)) {
            ra.addFlashAttribute("error", "새 비밀번호가 일치하지 않습니다.");
            return "redirect:/master/change-password" + ("true".equals(isInit) ? "?init=true" : "");
        }
        if (newPassword.length() < 4) {
            ra.addFlashAttribute("error", "새 비밀번호는 4자 이상이어야 합니다.");
            return "redirect:/master/change-password" + ("true".equals(isInit) ? "?init=true" : "");
        }

        String username = (String) session.getAttribute("masterUser");
        try {
            Map<String, Object> result = WebClient.create(userApiUrl)
                    .put()
                    .uri("/auth/change-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("username", username,
                            "currentPassword", currentPassword != null ? currentPassword : "",
                            "newPassword", newPassword))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                session.setAttribute("masterPasswordChanged", "Y");
                ra.addFlashAttribute("success", "비밀번호가 변경되었습니다.");
                return "redirect:/master/index";
            } else {
                ra.addFlashAttribute("error", "현재 비밀번호가 올바르지 않습니다.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "현재 비밀번호가 올바르지 않습니다.");
        }
        return "redirect:/master/change-password" + ("true".equals(isInit) ? "?init=true" : "");
    }

    @PostMapping("/master/admins/create")
    public String createAdmin(@RequestParam("aid") String aid,
                              @RequestParam("apw") String apw,
                              @RequestParam("aname") String aname,
                              @RequestParam(value = "aemail", required = false) String aemail,
                              @RequestParam(value = "aphone", required = false) String aphone,
                              RedirectAttributes ra) {
        try {
            Map<String, Object> result = WebClient.create(userApiUrl)
                    .post()
                    .uri("/admins")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of(
                            "aid", aid, "apw", apw, "aname", aname,
                            "aemail", aemail != null ? aemail : "",
                            "aphone", aphone != null ? aphone : ""))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                ra.addFlashAttribute("success", "관리자 계정이 생성되었습니다.");
            } else {
                String msg = result != null ? (String) result.get("message") : "생성에 실패했습니다.";
                ra.addFlashAttribute("error", msg);
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "이미 존재하는 아이디이거나 생성에 실패했습니다.");
        }
        return "redirect:/master/index";
    }

    @PostMapping("/master/admins/update")
    public String updateAdmin(@RequestParam("aid") String aid,
                              @RequestParam("aname") String aname,
                              @RequestParam(value = "aemail", required = false) String aemail,
                              @RequestParam(value = "aphone", required = false) String aphone,
                              RedirectAttributes ra) {
        try {
            WebClient.create(userApiUrl)
                    .put()
                    .uri("/admins/" + aid)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of(
                            "aname", aname,
                            "aemail", aemail != null ? aemail : "",
                            "aphone", aphone != null ? aphone : ""))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            ra.addFlashAttribute("success", "관리자 정보가 수정되었습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "수정에 실패했습니다.");
        }
        return "redirect:/master/index";
    }

    @PostMapping("/master/admins/delete")
    public String deleteAdmin(@RequestParam("aid") String aid, RedirectAttributes ra) {
        try {
            WebClient.create(userApiUrl)
                    .delete()
                    .uri("/admins/" + aid)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            ra.addFlashAttribute("success", "관리자 계정이 삭제되었습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "삭제에 실패했습니다.");
        }
        return "redirect:/master/index";
    }

    @PostMapping("/master/products/soft-delete")
    public String softDeleteProduct(@RequestParam("productId") Long productId,
                                    @RequestParam(value = "tab", required = false, defaultValue = "active") String tab,
                                    @RequestParam(value = "categoryId", required = false) Long categoryId,
                                    @RequestParam(value = "keyword", required = false) String keyword,
                                    @RequestParam(value = "sort", required = false, defaultValue = "latest") String sort,
                                    RedirectAttributes ra) {
        try {
            WebClient.create(userApiUrl)
                    .delete()
                    .uri("/products/" + productId)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            ra.addFlashAttribute("success", "상품을 삭제 처리했습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "상품 삭제 처리에 실패했습니다.");
        }
        return "redirect:" + redirectMasterProducts(tab, categoryId, keyword, sort);
    }

    @PostMapping("/master/products/restore")
    public String restoreProduct(@RequestParam("productId") Long productId,
                                 @RequestParam(value = "tab", required = false, defaultValue = "deleted") String tab,
                                 @RequestParam(value = "categoryId", required = false) Long categoryId,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 @RequestParam(value = "sort", required = false, defaultValue = "latest") String sort,
                                 RedirectAttributes ra) {
        try {
            WebClient.create(userApiUrl)
                    .patch()
                    .uri("/products/" + productId + "/restore")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            ra.addFlashAttribute("success", "상품을 복구했습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "상품 복구에 실패했습니다.");
        }
        return "redirect:" + redirectMasterProducts(tab, categoryId, keyword, sort);
    }

    @PostMapping("/master/products/hard-delete")
    public String hardDeleteProduct(@RequestParam("productId") Long productId,
                                    @RequestParam(value = "tab", required = false, defaultValue = "deleted") String tab,
                                    @RequestParam(value = "categoryId", required = false) Long categoryId,
                                    @RequestParam(value = "keyword", required = false) String keyword,
                                    @RequestParam(value = "sort", required = false, defaultValue = "latest") String sort,
                                    RedirectAttributes ra) {
        try {
            WebClient.create(userApiUrl)
                    .method(org.springframework.http.HttpMethod.DELETE)
                    .uri("/products/" + productId + "/hard")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            ra.addFlashAttribute("success", "상품을 영구 삭제했습니다.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "상품 영구 삭제에 실패했습니다.");
        }
        return "redirect:" + redirectMasterProducts(tab, categoryId, keyword, sort);
    }

    private boolean isPasswordNotChanged(HttpSession session) {
        String username = resolveMasterUsername(session);
        String refreshed = fetchMasterPasswordChanged(username);
        if (refreshed != null) {
            session.setAttribute("masterPasswordChanged", refreshed);
            return !"Y".equals(refreshed);
        }

        Object cached = session.getAttribute("masterPasswordChanged");
        return cached != null && !"Y".equals(normalizeYn(cached));
    }

    private List<Map<String, Object>> fetchMasterProducts(boolean deletedOnly, Long categoryId, String keyword, String sort) {
        URI uri = UriComponentsBuilder
                .fromUriString(userApiUrl)
                .path("/products/master")
                .queryParam("deletedOnly", deletedOnly)
                .queryParamIfPresent("categoryId", java.util.Optional.ofNullable(categoryId))
                .queryParamIfPresent("keyword",
                        java.util.Optional.ofNullable(keyword).map(String::trim).filter(v -> !v.isEmpty()))
                .queryParam("sort", normalizeMasterSort(sort))
                .build()
                .encode()
                .toUri();

        List<Map<String, Object>> products = WebClient.builder()
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                        .build())
                .build()
                .get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
        return products != null ? products : List.of();
    }

    private List<Map<String, Object>> fetchProductCategories() {
        List<Map<String, Object>> categories = WebClient.create(userApiUrl)
                .get()
                .uri("/product-categories")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .block();
        return categories != null ? categories : List.of();
    }

    private String redirectMasterProducts(String tab, Long categoryId, String keyword, String sort) {
        String normalizedTab = "deleted".equals(tab) ? "deleted" : "active";
        String normalizedKeyword = keyword != null ? keyword.trim() : "";
        return UriComponentsBuilder.fromPath("/master/products")
                .queryParam("tab", normalizedTab)
                .queryParamIfPresent("categoryId", java.util.Optional.ofNullable(categoryId))
                .queryParam("sort", normalizeMasterSort(sort))
                .queryParamIfPresent("keyword",
                        java.util.Optional.of(normalizedKeyword).filter(v -> !v.isEmpty()))
                .build()
                .encode()
                .toUriString();
    }

    private String normalizeMasterSort(String sort) {
        if ("updated".equals(sort) || "name".equals(sort)) {
            return sort;
        }
        return "latest";
    }

    private String fetchMasterPasswordChanged(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        try {
            Map<String, Object> result = WebClient.create(userApiUrl)
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/auth/password-status")
                            .queryParam("username", username)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            if (result == null) {
                return null;
            }
            return normalizeYn(result.get("passwordChanged"));
        } catch (Exception e) {
            return null;
        }
    }

    private String resolveMasterUsername(HttpSession session) {
        Object sessionUser = session.getAttribute("masterUser");
        if (sessionUser instanceof String text && !text.isBlank()) {
            return text;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            return null;
        }
        return authentication.getName();
    }

    private String normalizeYn(Object value) {
        if (value == null) {
            return null;
        }
        return "Y".equalsIgnoreCase(value.toString().trim()) ? "Y" : "N";
    }
}
