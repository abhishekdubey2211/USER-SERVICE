package com.nimap.user.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@RequiredArgsConstructor
public class JWTLogoutFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTLogoutFilter.class);
    private static final String LOGOUT_ENDPOINT = "/api/auth/logout";

    private final JWTUtil jwtUtil;
    private final EndUserRepository endUserRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !LOGOUT_ENDPOINT.equalsIgnoreCase(request.getServletPath()) || 
                !"POST".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                logger.warn("Missing or invalid Authorization header for logout");
                setErrorResponse(response, HttpStatus.BAD_REQUEST.value(), "Missing or invalid Authorization header", request.getRequestURI());
                return;
            }

            String token = authHeader.substring(7).trim();
            if (!jwtUtil.isTokenvalid(token)) {
                logger.warn("Invalid or expired token during logout");
                setErrorResponse(response, HttpStatus.UNAUTHORIZED.value(), "Token is invalid or expired", request.getRequestURI());
                return;
            }

            String username = jwtUtil.getUsernameFromToken(token);
            Optional<EndUser> optionalUser = endUserRepository.findByEmailOrUsername(username, username);
            if (optionalUser.isEmpty()) {
                logger.warn("User not found in DB during logout: {}", username);
                setErrorResponse(response, HttpStatus.NOT_FOUND.value(), "User not found during logout", request.getRequestURI());
                return;
            }

            EndUser user = optionalUser.get();
            user.setUniqueSessionKey(null);
            endUserRepository.save(user);

            // Clear Authorization header (client-managed in practice)
            response.setHeader("Authorization", "");

            // Clear refresh token cookie
            Cookie clearRefreshToken = new Cookie("refreshToken", "");
            clearRefreshToken.setHttpOnly(true);
            clearRefreshToken.setSecure(true);
            clearRefreshToken.setMaxAge(0);
            clearRefreshToken.setPath("/refresh-token");
            response.addCookie(clearRefreshToken);

            logger.info("User [{}] logged out successfully", username);

            // ✅ Success response
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            StandardResponse<Object> successResponse = new StandardResponse<>(
                    HttpServletResponse.SC_OK,
                    "Logout successful",
                    null,
                    request.getRequestURI()
            );
            objectMapper.writeValue(response.getOutputStream(), successResponse);

        } catch (Exception ex) {
            logger.error("Unexpected error during logout", ex);
            setErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error during logout", request.getRequestURI());
        }
    }

    private void setErrorResponse(HttpServletResponse response, int status, String message, String path) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        StandardResponse<Object> errorResponse = new StandardResponse<>(status, message, null, path);
        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}
