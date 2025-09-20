package com.nimap.user.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimap.user.dto.JwtAuthenticationToken;
import com.nimap.user.dto.StandardResponse;
import com.nimap.user.model.EndUser;
import com.nimap.user.repository.EndUserRepository;
import com.nimap.user.security.utils.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class JWTRefreshFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTRefreshFilter.class);

    private final JWTUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final EndUserRepository endUserRepository;
    private final ObjectMapper objectMapper;

    private static final String REFRESH_ENDPOINT = "/api/auth/refresh-token";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !REFRESH_ENDPOINT.equals(request.getServletPath()) || 
                !"POST".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            String refreshToken = extractJwtFromCookies(request);
            if (refreshToken == null) {
                logger.warn("Refresh token not found in cookies.");
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Refresh token not found", request.getRequestURI());
                return;
            }

            JwtAuthenticationToken authRequest = new JwtAuthenticationToken(refreshToken);
            Authentication authentication = authenticationManager.authenticate(authRequest);

            if (!authentication.isAuthenticated()) {
                logger.warn("Refresh token authentication failed.");
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Authentication failed", request.getRequestURI());
                return;
            }

            String username = authentication.getName();
            Map<String, Object> claims = jwtUtil.getClaims(refreshToken);
            String tokenSessionKey = (String) claims.get("loginSessionKey");

            if (tokenSessionKey == null || tokenSessionKey.isBlank()) {
                logger.warn("Session key missing in refresh token for user: {}", username);
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Missing session key in token", request.getRequestURI());
                return;
            }

            Optional<EndUser> optionalUser = endUserRepository.findByEmailOrUsername(username, username);
            if (optionalUser.isEmpty()) {
                logger.warn("User not found for username: {}", username);
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "User not found", request.getRequestURI());
                return;
            }

            EndUser user = optionalUser.get();
            String dbSessionKey = user.getUniqueSessionKey();

            if (!tokenSessionKey.equals(dbSessionKey)) {
                logger.warn("Session key mismatch for user: {}. Token: {}, DB: {}", username, tokenSessionKey, dbSessionKey);
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Session key mismatch. Please re-login.", request.getRequestURI());
                return;
            }

            logger.info("Refresh token and session key validated successfully for user: {}", username);

            // ✅ Generate new access token
            String newAccessToken = jwtUtil.generateToken(claims, username, 15 * 60 * 1000);
            response.setHeader("Authorization", "Bearer " + newAccessToken);

            // ✅ Optionally regenerate refresh token if < 1 day left
            long remainingSeconds = jwtUtil.getTokenRemainingSeconds(refreshToken);
            String finalRefreshToken = refreshToken;
            if (remainingSeconds < 24 * 60 * 60) {
                finalRefreshToken = jwtUtil.generateToken(claims, username, 7 * 24 * 60 * 60 * 1000);
                Cookie newCookie = new Cookie("refreshToken", finalRefreshToken);
                newCookie.setHttpOnly(true);
                newCookie.setSecure(true);
                newCookie.setPath(REFRESH_ENDPOINT);
                newCookie.setMaxAge(7 * 24 * 60 * 60);
                response.addCookie(newCookie);
            }

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            logger.error("Error in JWTRefreshFilter: {}", e.getMessage(), e);
            setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Refresh failed. Please login again.", request.getRequestURI());
        }
    }

    private String extractJwtFromCookies(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if ("refreshToken".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private void setErrorResponse(HttpServletResponse response, int status, String message, String path) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        StandardResponse<Object> errorResponse = new StandardResponse<>(status, message, null, path);
        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}
