package com.example.reconciliation;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class WorkshopAuthenticationFilter extends OncePerRequestFilter {
    static final String MERCHANT_ATTRIBUTE = "com.example.reconciliation.merchant";

    private static final Map<String, String> MERCHANTS = Map.of(
            "Bearer workshop-token-a", "merchant-a",
            "Bearer workshop-token-b", "merchant-b");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        String merchant = authorization == null ? null : MERCHANTS.get(authorization);
        if (merchant == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }
        request.setAttribute(MERCHANT_ATTRIBUTE, merchant);
        chain.doFilter(request, response);
    }
}
