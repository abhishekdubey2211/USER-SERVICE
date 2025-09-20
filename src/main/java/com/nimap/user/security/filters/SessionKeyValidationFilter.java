package com.nimap.user.security.filters;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimap.user.model.EndUser;
import com.nimap.user.repository.EndUserRepository;
import com.nimap.user.security.utils.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
public class SessionKeyValidationFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final EndUserRepository endUserRepository;

    private final ObjectMapper objectMapper=new ObjectMapper();

    public SessionKeyValidationFilter(JWTUtil jwtUtil, EndUserRepository endUserRepository) {
        this.jwtUtil = jwtUtil;
        this.endUserRepository = endUserRepository;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            Optional<EndUser> optionalUser = endUserRepository.findByEmailOrUsername(username, username);

            if (optionalUser.isPresent()) {
                EndUser user = optionalUser.get();

                String token = extractJwtFromRequest(request);
                String sessionKeyFromToken = jwtUtil.extractClaim(token, "loginSessionKey");

                if (sessionKeyFromToken == null || !sessionKeyFromToken.equals(user.getUniqueSessionKey())) {
                    log.warn("Invalid or expired session key for user: {}", username);
                    setUnauthorizedResponse(response, "Invalid session. Please log in again.", request.getRequestURI());
                    return;
                }
            } else {
                log.warn("User not found during session validation: {}", username);
                setUnauthorizedResponse(response, "User not found.", request.getRequestURI());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
    private void setUnauthorizedResponse(HttpServletResponse response, String message, String path) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        com.nimap.user.dto.StandardResponse<Object> responseBody = new com.nimap.user.dto.StandardResponse<>(
            HttpServletResponse.SC_UNAUTHORIZED,
            message,
            null,
            path
        );

        objectMapper.writeValue(response.getOutputStream(), responseBody);
    }


    private String extractJwtFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
