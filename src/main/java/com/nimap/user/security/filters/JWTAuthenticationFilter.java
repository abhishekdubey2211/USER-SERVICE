package com.nimap.user.security.filters;

import com.nimap.user.security.CustomUserDetailsService;
import com.nimap.user.security.utils.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(JWTAuthenticationFilter.class);

	@Autowired
	private JWTUtil jwtUtil;

	@Autowired
	private CustomUserDetailsService userDetailService;

    private final String LOGIN_URL ="/api/auth/login";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		logger.debug("AuthTokenFilter triggered for URL: {}", request.getRequestURI());

		try {
			if (!request.getServletPath().equals(LOGIN_URL)) {
				filterChain.doFilter(request, response);
				return;
			}

			String bearerToken = request.getHeader("Authorization"); // or "access_token" if you're using that
			String jwt = jwtUtil.extractTokenFromHeader(bearerToken);

			if (jwt != null && jwtUtil.isTokenvalid(jwt)) {
				String username = jwtUtil.getUsernameFromToken(jwt);
				logger.debug("JWT Token valid. Extracted username: {}", username);

				if (SecurityContextHolder.getContext().getAuthentication() == null) {
					UserDetails userDetails = userDetailService.loadUserByUsername(username);
					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());
					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authentication);
				}
			}
		} catch (Exception e) {
			logger.error("Exception in AuthTokenFilter: {}", e.getMessage(), e);
		}
		filterChain.doFilter(request, response);
	}
}
