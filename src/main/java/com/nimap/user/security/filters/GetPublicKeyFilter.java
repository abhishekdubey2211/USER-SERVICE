package com.nimap.user.security.filters;

import com.nimap.user.encryption.util.KeyPairGeneratorUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;

public class GetPublicKeyFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(GetPublicKeyFilter.class);
    private static final String PUBLIC_KEY_ENDPOINT = "/api/auth/get_publickey";

    private final KeyPairGeneratorUtil keyPairGeneratorUtil;

    public GetPublicKeyFilter(KeyPairGeneratorUtil keyPairGeneratorUtil) {
        this.keyPairGeneratorUtil = keyPairGeneratorUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!request.getServletPath().equals(PUBLIC_KEY_ENDPOINT) ||
                !"GET".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        logger.info("Intercepted public key request at {}", PUBLIC_KEY_ENDPOINT);

        try {
            String base64PublicKey = keyPairGeneratorUtil.getBase64PublicKey();

            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_OK);

            String json = "{\"publicKey\": \"" + base64PublicKey + "\"}";

            try (PrintWriter out = response.getWriter()) {
                out.print(json);
                out.flush();
            }

            logger.debug("Public key returned successfully");

        } catch (Exception e) {
            logger.error("Failed to fetch public key", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to fetch public key");
        }
    }
}
