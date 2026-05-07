package com.identityengine.engine.controllers;

import com.identityengine.engine.data.entities.AuthSession;
import com.identityengine.engine.data.repositories.AuthSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class AuthPageController {

    private final AuthSessionRepository authSessionRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    @GetMapping("/auth/verify")
    public String verifyPage(
            @RequestParam("session") String sessionIdRaw,
            Model model,
            HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        UUID sessionId;
        try {
            sessionId = UUID.fromString(sessionIdRaw);
        } catch (IllegalArgumentException e) {
            return "auth-flow-error";
        }

        Optional<AuthSession> opt = authSessionRepository.findById(sessionId);
        if (opt.isEmpty()) {
            return "auth-flow-error";
        }

        AuthSession session = opt.get();
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            return "redirect:" + appendErrorParam(session.getRedirectUri(), "session_expired");
        }

        model.addAttribute("sessionId", sessionId.toString());
        model.addAttribute("apiBase", baseUrl);
        model.addAttribute("redirectUri", session.getRedirectUri());
        return "auth-verify";
    }

    private static String appendErrorParam(String redirectUri, String errorCode) {
        String sep = redirectUri.contains("?") ? "&" : "?";
        return redirectUri + sep + "error=" + URLEncoder.encode(errorCode, StandardCharsets.UTF_8);
    }
}
