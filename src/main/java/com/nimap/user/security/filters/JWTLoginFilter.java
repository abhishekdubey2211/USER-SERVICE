package com.nimap.user.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimap.user.dto.LoginRequest;
import com.nimap.user.repository.EndUserRepository;
import com.nimap.user.security.utils.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JWTLoginFilter  extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTLoginFilter .class);

    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final EndUserRepository endUserRepository;
    private final String LOGIN_URL ="/api/auth/login";

    public JWTLoginFilter (AuthenticationManager authenticationManager, JWTUtil jwtUtil, EndUserRepository endUserRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.endUserRepository = endUserRepository;
        logger.info("JWTAuthenticationFilter initialized.");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!request.getServletPath().equals(LOGIN_URL)  || 
                !"POST".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        logger.info("Intercepted login request at "+LOGIN_URL);

        try {
            LoginRequest loginRequest = new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);

            logger.debug("Authenticating user: {}", loginRequest.getEmail());

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());

            Authentication authResult = authenticationManager.authenticate(authToken);

            if (authResult.isAuthenticated()) {
                String loginSessionKey = UUID.randomUUID().toString();

                Map<String, Object> claims = new HashMap<>();
                claims.put("loginSessionKey", loginSessionKey);

                String accessToken = jwtUtil.generateToken(claims, authResult.getName(), 15 * 60 * 1000); // 15 mins
                String refreshToken = jwtUtil.generateToken(claims, authResult.getName(), 7 * 24 * 60 * 60 * 1000); // 7 days

                logger.debug("Generated access and refresh tokens for: {}", authResult.getName());

                // Update DB
                endUserRepository.findByEmailOrUsername(authResult.getName(), authResult.getName()).ifPresent(user -> {
                    user.setUniqueSessionKey(loginSessionKey);
                    endUserRepository.save(user);
                    logger.info("SessionKey and RefreshToken saved for user: {}", user.getEmail());
                });

                response.setHeader("Authorization", "Bearer " + accessToken);
                Cookie refreshCookie = new Cookie("refreshToken", refreshToken);
                
                refreshCookie.setHttpOnly(true);
                refreshCookie.setSecure(true);
                refreshCookie.setPath("/api/auth/refresh-token");
                refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
                response.addCookie(refreshCookie);
                logger.debug("Refresh token cookie set for user: {}", authResult.getName());
            }
            
        } catch (IOException e) {
            logger.error("Failed to process login request: {}", e.getMessage(), e);
            throw new AuthenticationServiceException("Invalid login request format", e);
        } catch (Exception ex) {
            logger.error("Authentication error: {}", ex.getMessage(), ex);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
