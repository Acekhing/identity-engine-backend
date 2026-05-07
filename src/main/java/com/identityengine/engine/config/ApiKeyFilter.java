package com.identityengine.engine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.identityengine.engine.data.entities.ApiKey;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.enums.ApiKeyStatus;
import com.identityengine.engine.data.enums.ClientStatus;
import com.identityengine.engine.data.repositories.ApiKeyRepository;
import com.identityengine.engine.dtos.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@Order(1)
@RequiredArgsConstructor
public class ApiKeyFilter extends OncePerRequestFilter {

    private final ApiKeyRepository apiKeyRepository;
    private final ObjectMapper objectMapper;

    private static final String API_KEY_HEADER = "X-API-Key";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        return path.startsWith("/api/auth/")
                || path.startsWith("/api/portal/")
                || path.startsWith("/api/admin/")
                || path.startsWith("/api/analytics/")
                || path.startsWith("/auth/")
                || isEmbeddedUiPath(path)
                || path.startsWith("/swagger-ui")
                || path.startsWith("/api-docs")
                || path.startsWith("/v3/api-docs");
    }

    /** Hosted Vite apps (with or without trailing slash); must skip ApiKeyFilter. */
    private static boolean isEmbeddedUiPath(String path) {
        if (path.equals("/")) {
            return true;
        }
        if (path.equals("/developer") || path.startsWith("/developer/")) {
            return true;
        }
        if (path.equals("/demo") || path.startsWith("/demo/")) {
            return true;
        }
        if (path.equals("/admin") || path.startsWith("/admin/")) {
            return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String keyValue = request.getHeader(API_KEY_HEADER);

        if (keyValue == null || keyValue.isBlank()) {
            sendError(response, 401, "Missing X-API-Key header");
            return;
        }

        Optional<ApiKey> apiKeyOpt = apiKeyRepository.findByKeyValue(keyValue);
        if (apiKeyOpt.isEmpty()) {
            sendError(response, 401, "Invalid API key");
            return;
        }

        ApiKey apiKey = apiKeyOpt.get();

        if (apiKey.getStatus() != ApiKeyStatus.Active) {
            sendError(response, 401, "API key has been revoked");
            return;
        }

        Client client = apiKey.getClient();
        if (client == null) {
            sendError(response, 401, "API key is not attached to any client app");
            return;
        }

        if (client.getStatus() != ClientStatus.Active) {
            sendError(response, 403, "Client is not active");
            return;
        }

        apiKey.setLastUsedAt(LocalDateTime.now());
        apiKeyRepository.save(apiKey);

        request.setAttribute("authenticatedClient", client);
        request.setAttribute("authenticatedApiKey", apiKey);
        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        ApiResponse<Void> body = ApiResponse.error(status, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
