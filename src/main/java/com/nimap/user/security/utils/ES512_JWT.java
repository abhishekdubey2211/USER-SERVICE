package com.nimap.user.security.utils;

import io.jsonwebtoken.*;
import jakarta.annotation.PostConstruct;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ES512_JWT {
	private final long EXPIRATION_TIME = 60 * 60; // 1 hour
	private final long REFRESH_EXPIRATION_TIME = 24 * 60 * 60; // 24 hours
	private final String PRIVATE_KEY_FILE = "ec_private_key.pem";
	private final String PUBLIC_KEY_FILE = "ec_public_key.pem";
	private KeyPair keyPair;
	private static final Logger logger = LoggerFactory.getLogger(ES512_JWT.class);

	@PostConstruct
	private void init()
			throws NoSuchAlgorithmException, IOException, InvalidKeySpecException, InvalidAlgorithmParameterException {
		keyPair = loadOrGenerateKeyPair();
	}

	private KeyPair loadOrGenerateKeyPair()
			throws IOException, NoSuchAlgorithmException, InvalidKeySpecException, InvalidAlgorithmParameterException {
		if (Files.exists(Paths.get(PRIVATE_KEY_FILE)) && Files.exists(Paths.get(PUBLIC_KEY_FILE))) {
			byte[] privateKeyBytes = Files.readAllBytes(Paths.get(PRIVATE_KEY_FILE));
			byte[] publicKeyBytes = Files.readAllBytes(Paths.get(PUBLIC_KEY_FILE));
			KeyFactory keyFactory = KeyFactory.getInstance("EC");
			ECPrivateKey privateKey = (ECPrivateKey) keyFactory.generatePrivate(
					new PKCS8EncodedKeySpec(Base64.getDecoder().decode(extractPemContent(privateKeyBytes))));
			ECPublicKey publicKey = (ECPublicKey) keyFactory.generatePublic(
					new X509EncodedKeySpec(Base64.getDecoder().decode(extractPemContent(publicKeyBytes))));
			return new KeyPair(publicKey, privateKey);
		} else {
			KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC");
			keyPairGenerator.initialize(new ECGenParameterSpec("secp521r1")); // ✅ Changed from secp256r1 to secp521r1
			KeyPair keyPair = keyPairGenerator.generateKeyPair();
			saveToFile(PUBLIC_KEY_FILE, convertPublicKeyToPEM((ECPublicKey) keyPair.getPublic()));
			saveToFile(PRIVATE_KEY_FILE, convertPrivateKeyToPEM((ECPrivateKey) keyPair.getPrivate()));
			log.info("New EC key pair generated and stored.");
			return keyPair;
		}
	}

	public Claims parseToken(String token) {
		if (token == null || token.trim().isEmpty()) {
			throw new JwtException("Invalid Authorization key: Token is null or empty.");
		}
		try {
			return Jwts.parser().verifyWith(keyPair.getPublic()).build().parseSignedClaims(token).getPayload();
		} catch (MalformedJwtException e) {
			throw new JwtException("Malformed Authorization key: Invalid JWT token.");
		} catch (ExpiredJwtException e) {
			throw new JwtException("Expired Authorization key: JWT token has expired.");
		} catch (UnsupportedJwtException e) {
			throw new JwtException("Unsupported Authorization key: JWT token type is unsupported.");
		} catch (SecurityException e) {
			throw new JwtException("Invalid Authorization key: Signature validation failed.");
		} catch (IllegalArgumentException e) {
			throw new JwtException("Malformed Authorization key: JWT claims string is empty.");
		} catch (Exception e) {
			throw new JwtException("Authorization key validation failed due to an unexpected error.");
		}
	}

	private String convertPublicKeyToPEM(ECPublicKey publicKey) {
		return "-----BEGIN PUBLIC KEY-----\n" + Base64.getMimeEncoder().encodeToString(publicKey.getEncoded())
				+ "\n-----END PUBLIC KEY-----\n";
	}

	private String convertPrivateKeyToPEM(ECPrivateKey privateKey) {
		return "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder().encodeToString(privateKey.getEncoded())
				+ "\n-----END PRIVATE KEY-----\n";
	}

	private void saveToFile(String fileName, String content) throws IOException {
		Files.write(Paths.get(fileName), content.getBytes());
	}

	private String extractPemContent(byte[] pemFileContent) {
		String pemString = new String(pemFileContent);
		return pemString.replaceAll("-----BEGIN .*-----", "").replaceAll("-----END .*-----", "").replaceAll("\\s+", "");
	}

	public String generateToken(Map<String, Object> claims, String subject, String tokenType) {
		long expirationTime = tokenType.equalsIgnoreCase("REFRESH") ? REFRESH_EXPIRATION_TIME : EXPIRATION_TIME;
		claims = new HashMap<>(claims);
		claims.put("token_type", tokenType + "_TOKEN");

		return Jwts.builder().claims(claims).subject(subject).issuedAt(Date.from(Instant.now()))
				.expiration(Date.from(Instant.now().plusSeconds(expirationTime)))
				.signWith(keyPair.getPrivate(), Jwts.SIG.ES512) // ✅ Changed to ES512
				.compact();
	}

	public boolean validateJwtToken(String token) {
		parseToken(token);
		return true;
	}

	public String getUsernameFromToken(String token) {
		return parseToken(token).getSubject();
	}

	public String getClaimsAsJson(String token) {
		return new Gson().toJson(parseToken(token));
	}

	public boolean isTokenvalid(String token)  {
		return parseToken(token).getExpiration().after(new Date());
	}
	
	public boolean hasRole(String token, String role) {
		List<String> roles = (List<String>) parseToken(token).get("roles");
		return roles != null && roles.contains(role);
	}

	public Object getClaimFromToken(String token, String claimKey) {
		return parseToken(token).get(claimKey);
	}

	public String refreshToken(String token) {
		Claims claims = parseToken(token);
		return generateToken(claims, claims.getSubject(), "REFRESH");
	}

	public Date getTokenExpiry(String token) {
		return parseToken(token).getExpiration();
	}
	
	public Map<String, Object> getClaims(String jwtToken) {
		Map<String, Object> claimsMap = new HashMap<>();
		Claims claims = parseToken(jwtToken);
		claimsMap.putAll(claims);
		return claimsMap;
	}

	public static void main(String[] args)
			throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidAlgorithmParameterException, IOException {
		ES512_JWT jwtUtility = new ES512_JWT();
		jwtUtility.init();
		String subject = "testUser";
		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", List.of("USER", "ADMIN"));

		String token = jwtUtility.generateToken(claims, subject, "LOGIN");
		log.info("Generated Token: {}", token);
		log.info("Validate Token: {}", jwtUtility.validateJwtToken(token));
		log.info("Username from Token: {}", jwtUtility.getUsernameFromToken(token));
		log.info("Claims as JSON: {}", jwtUtility.getClaimsAsJson(token));
		log.info("Is Token Valid? {}", jwtUtility.isTokenvalid(token));
		log.info("Has ADMIN Role? {}", jwtUtility.hasRole(token, "ADMIN"));
		log.info("JWT Token Expiry: {}", jwtUtility.getTokenExpiry(token));

		String refreshedToken = jwtUtility.refreshToken(token);
		log.info("Refreshed Token: {}", refreshedToken);
		log.info("Is Refreshed Token Valid? {}", jwtUtility.isTokenvalid(refreshedToken));
	}
}
