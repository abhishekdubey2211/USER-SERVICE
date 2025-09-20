package com.nimap.user.security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimap.user.encryption.util.KeyPairGeneratorUtil;
import com.nimap.user.repository.EndUserRepository;
import com.nimap.user.security.filters.GetPublicKeyFilter;
import com.nimap.user.security.filters.JWTAuthenticationProvider;
import com.nimap.user.security.filters.JWTLoginFilter;
import com.nimap.user.security.filters.JWTLogoutFilter;
import com.nimap.user.security.filters.JWTRefreshFilter;
import com.nimap.user.security.filters.JwtValidationFilter;
import com.nimap.user.security.filters.SessionKeyValidationFilter;
import com.nimap.user.security.utils.JWTUtil;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final CustomUserDetailsService userDetailsService;
	private final JWTUtil jwtUtil;
	private final EndUserRepository endUserRepository;
    private final ObjectMapper objectMapper;
    private final KeyPairGeneratorUtil keyPairGeneratorUtil;

    @Bean
    public JWTLoginFilter jwtLoginFilter(AuthenticationManager authManager) {
        return new JWTLoginFilter(authManager, jwtUtil, endUserRepository);
    }

    @Bean
    public JWTRefreshFilter refreshFilter(AuthenticationManager authManager) {
        return new JWTRefreshFilter(jwtUtil, authManager, endUserRepository, objectMapper);
    }

    @Bean
    public JwtValidationFilter jwtValidationFilter(AuthenticationManager authManager) {
        return new JwtValidationFilter(authManager);
    }

    @Bean
    public SessionKeyValidationFilter sessionKeyValidationFilter() {
        return new SessionKeyValidationFilter(jwtUtil, endUserRepository);
    }

    @Bean
    public JWTLogoutFilter jwtLogoutFilter() {
        return new JWTLogoutFilter(jwtUtil, endUserRepository, objectMapper);
    }

    @Bean
    public GetPublicKeyFilter getPublicKeyFilter() {
        return new GetPublicKeyFilter(keyPairGeneratorUtil);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authManager) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/get_publickey", "/api/auth/login", "/api/auth/**", "/api/users", "/swagger-ui/**", "/v3/api-docs/**")
            	    .permitAll()
                .anyRequest().authenticated()
            )
            .authenticationProvider(daoAuthenticationProvider())
//            .authenticationProvider(jwtAuthenticationProvider())

            .addFilterBefore(getPublicKeyFilter(), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtLoginFilter(authManager), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtLogoutFilter(), JWTLoginFilter.class)
            .addFilterBefore(refreshFilter(authManager), JWTLogoutFilter.class)
            .addFilterBefore(jwtValidationFilter(authManager), JWTRefreshFilter.class)
            .addFilterAfter(sessionKeyValidationFilter(), JwtValidationFilter.class);

        return http.build();
    }



	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:8080"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-CSRF-TOKEN"));
		config.setAllowCredentials(true);
		config.setMaxAge(3600L);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}

	@Bean
	public JWTAuthenticationProvider jwtAuthenticationProvider() {
		return new JWTAuthenticationProvider(jwtUtil, userDetailsService);
	}

	@Bean
	public AuthenticationManager authenticationManager() {
		return new ProviderManager(Arrays.asList(daoAuthenticationProvider(), 
				jwtAuthenticationProvider()));
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationProvider daoAuthenticationProvider() {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder());
		return authProvider;
	}

	@Bean
	public PasswordEncoder Argon2PasswordEncoder() {
		int saltLength = 16;
		int hashLength = 32;
		int parallelism = 1;
		int memory = 131072;
		int iterations = 5;
		return new Argon2PasswordEncoder(saltLength, hashLength, parallelism, memory, iterations);
	}
}
