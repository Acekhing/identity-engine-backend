package com.identityengine.engine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.repositories.PortalUserRepository;
import com.identityengine.engine.dtos.ApiResponse;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
@Order(0)
@RequiredArgsConstructor
public class PortalJwtFilter extends OncePerRequestFilter {

    public static final String CURRENT_PORTAL_USER_ATTR = "authenticatedPortalUser";

    private final JwtUtil jwtUtil;
    private final PortalUserRepository portalUserRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (!path.startsWith("/api/portal/")) {
            return true;
        }
        return path.equals("/api/portal/login") || path.equals("/api/portal/register");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, 401, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();

        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            sendError(response, 401, "Invalid or expired token");
            return;
        }

        UUID userId;
        try {
            userId = UUID.fromString(claims.getSubject());
        } catch (Exception e) {
            sendError(response, 401, "Invalid token subject");
            return;
        }

        Optional<PortalUser> userOpt = portalUserRepository.findById(userId);
        if (userOpt.isEmpty()) {
            sendError(response, 401, "Portal user not found");
            return;
        }

        request.setAttribute(CURRENT_PORTAL_USER_ATTR, userOpt.get());
        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        ApiResponse<Void> body = ApiResponse.error(status, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
