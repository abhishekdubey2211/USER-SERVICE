package com.nimap.user.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimap.user.dto.JwtAuthenticationToken;
import com.nimap.user.dto.StandardResponse;
import com.nimap.user.exception.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

public class JwtValidationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtValidationFilter.class);
    private static final String DEFAULT_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";
    private final String LOGIN_URL ="/api/auth/login";

    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtValidationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    private static final Set<String> SKIPPED_PATHS = Set.of(
    	    "/api/auth/login",
    	    "/api/auth/get_publickey"
    	);

    	@Override
    	protected boolean shouldNotFilter(HttpServletRequest request) {
    	    return SKIPPED_PATHS.contains(request.getServletPath());
    	}

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = extractJwtFromRequest(request);

            if (token == null) {
                logger.warn("Authorization header or Bearer token not found");
                setUnauthorizedResponse(response, "Authorization Token Not Found", request.getRequestURI());
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                logger.debug("JWT token found in request header.");

                JwtAuthenticationToken authenticationToken = new JwtAuthenticationToken(token);
                Authentication authResult = authenticationManager.authenticate(authenticationToken);

                if (authResult.isAuthenticated()) {
                    SecurityContextHolder.getContext().setAuthentication(authResult);
                    logger.debug("JWT token authenticated successfully for user: {}", authResult.getName());
                }
            }

            filterChain.doFilter(request, response);

        } catch (JwtException ex) {
            logger.warn("JWT validation failed: {}", ex.getMessage());
            setUnauthorizedResponse(response, ex.getMessage(), request.getRequestURI());
        } catch (Exception ex) {
            logger.error("Unexpected error during JWT validation: {}", ex.getMessage(), ex);
            setUnauthorizedResponse(response, "Invalid or expired Authorization JWT token", request.getRequestURI());
        }
    }

    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(DEFAULT_HEADER);
        if (bearerToken != null && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length()).trim();
        }
        return null;
    }

    private void setUnauthorizedResponse(HttpServletResponse response, String message, String path) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        StandardResponse<Object> responseBody = new StandardResponse<>(
            HttpServletResponse.SC_UNAUTHORIZED,
            message,
            null,
            path
        );

        objectMapper.writeValue(response.getOutputStream(), responseBody);
    }
}
