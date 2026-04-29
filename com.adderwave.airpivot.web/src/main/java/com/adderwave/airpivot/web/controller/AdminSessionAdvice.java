package com.adderwave.airpivot.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@ControllerAdvice(annotations = Controller.class)
public class AdminSessionAdvice {

    @Value("${api.user-url}")
    private String userApiUrl;

    @ModelAttribute
    public void populateAdminSessionMeta(HttpServletRequest request, HttpSession session, Map<String, Object> model) {
        String uri = request.getRequestURI();
        if (uri == null || !uri.startsWith("/admin") || uri.startsWith("/admin/login")) {
            return;
        }

        String adminUser = asText(session.getAttribute("adminUser"));
        String adminName = asText(session.getAttribute("adminName"));
        String adminEmail = asText(session.getAttribute("adminEmail"));

        if (adminUser != null && (adminName == null || adminEmail == null)) {
            try {
                Map<?, ?> admin = WebClient.create(userApiUrl)
                        .get()
                        .uri("/admins/" + adminUser)
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();

                if (admin != null) {
                    String refreshedName = asText(admin.get("aname"));
                    String refreshedEmail = asText(admin.get("aemail"));

                    if (refreshedName != null) {
                        adminName = refreshedName;
                        session.setAttribute("adminName", refreshedName);
                    }
                    if (refreshedEmail != null) {
                        adminEmail = refreshedEmail;
                        session.setAttribute("adminEmail", refreshedEmail);
                    }
                }
            } catch (Exception ignored) {
                // Keep existing session values when the user API is temporarily unavailable.
            }
        }

        model.put("adminDisplayName", adminName != null ? adminName : "관리자");
        model.put("adminDisplayEmail", adminEmail != null ? adminEmail : "-");
    }

    private String asText(Object value) {
        if (value == null) return null;
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }
}
