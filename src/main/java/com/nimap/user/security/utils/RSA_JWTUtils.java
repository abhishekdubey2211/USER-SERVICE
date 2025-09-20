//package com.nimap.user.security.utils;
//import io.jsonwebtoken.*;
//import jakarta.annotation.PostConstruct;
//
//import java.io.FileWriter;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.security.*;
//import java.security.spec.InvalidKeySpecException;
//import java.security.spec.PKCS8EncodedKeySpec;
//import java.security.spec.X509EncodedKeySpec;
//import java.time.Instant;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//
//import org.springframework.stereotype.Component;
//
//import lombok.extern.slf4j.Slf4j;
//import com.google.gson.Gson;
//
//@Slf4j
//@Component
//public class RSA_JWTUtils {
//
//	private static final String PRIVATE_KEY_FILE = "private.pem";
//	private static final String PUBLIC_KEY_FILE = "public.pem";
//	private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 hour
//	private static final long REFRESH_EXPIRATION_TIME = 24000 * 60 * 60; // 24 hour
//	private static final PublicKey publicKey = getPublicKey();
//	private static final PrivateKey privateKey = getPrivateKey();
//
//	@PostConstruct
//	private static void init() throws NoSuchAlgorithmException, IOException {
//		generateRSAPrivatePublicKeys();
//	}
//
//	private static  void generateRSAPrivatePublicKeys() throws NoSuchAlgorithmException, IOException {
//		KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
//		keyPairGen.initialize(2048); // 2048-bit key
//		KeyPair pair = keyPairGen.generateKeyPair();
//
//		String publicKeyContent = "-----BEGIN PUBLIC KEY-----\n" + encodeKey(pair.getPublic().getEncoded())
//				+ "\n-----END PUBLIC KEY-----";
//		String privateKeyContent = "-----BEGIN PRIVATE KEY-----\n" + encodeKey(pair.getPrivate().getEncoded())
//				+ "\n-----END PRIVATE KEY-----";
//
//		writeToFile(PUBLIC_KEY_FILE, publicKeyContent);
//		writeToFile(PRIVATE_KEY_FILE, privateKeyContent);
//
//		System.out.println("🔐 RSA key pair generated: public.pem and private.pem");
//	}
//
//	private static String encodeKey(byte[] keyBytes) {
//		String encoded = Base64.getEncoder().encodeToString(keyBytes);
//		return encoded.replaceAll("(.{64})", "$1\n");
//	}
//
//	private static void writeToFile(String filename, String content) throws IOException {
//		try (FileWriter out = new FileWriter(filename)) {
//			out.write(content);
//		}
//	}
//
//	private static PrivateKey getPrivateKey() {
//		try {
//			byte[] keyBytes = Base64.getDecoder()
//					.decode(new String(Files.readAllBytes(Paths.get(PRIVATE_KEY_FILE)))
//							.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "")
//							.replaceAll("\\s", ""));
//			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//			return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
//		} catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException e) {
//			log.error("❌ Failed to load private key from file: {}", PRIVATE_KEY_FILE, e);
//			throw new RuntimeException("Private key loading failed", e);
//		}
//	}
//
//	private static PublicKey getPublicKey() {
//		byte[] keyBytes;
//		try {
//			keyBytes = Base64.getDecoder()
//					.decode(new String(Files.readAllBytes(Paths.get(PUBLIC_KEY_FILE)))
//							.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "")
//							.replaceAll("\\s", ""));
//			KeyFactory keyFactory;
//			keyFactory = KeyFactory.getInstance("RSA");
//			return keyFactory.generatePublic(new X509EncodedKeySpec(keyBytes));
//		} catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException e) {
//			log.error("❌ Failed to load public key from file: {}", PUBLIC_KEY_FILE, e);
//			throw new RuntimeException("Public key loading failed", e);
//		}
//	}
//
//	public String generateTokenfromUsername(Map<String, Object> claims, String subject, String tokenType) {
//		long expirationTime;
//		claims = new HashMap<>(claims); // Avoid modifying original map
//		claims.put("token_type", tokenType + "_TOKEN");
//		expirationTime = switch (tokenType.toUpperCase()) {
//		case "LOGIN" -> EXPIRATION_TIME; // Assume this is defined as 900 (15 min)
//		case "REFRESH" -> REFRESH_EXPIRATION_TIME; // Assume this is defined as 86400 (24 hours)
//		default -> 900; // 15 minutes fallback
//		};
//		return Jwts.builder().claims(claims).subject(subject).issuedAt(Date.from(Instant.now()))
//				.expiration(Date.from(Instant.now().plusSeconds(expirationTime))).signWith(privateKey).compact();
//	}
//
//	private Claims parseToken(String token) {
//		validateJwtToken(token);
//		try {
//			return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
//		} catch (ExpiredJwtException e) {
//			log.warn("JWT token is expired: {}", e.getMessage());
//			return e.getClaims(); // return claims if you still want to read them even if expired
//		} catch (JwtException e) {
//			log.error("JWT processing error: {}", e.getMessage());
//			throw new RuntimeException("Invalid JWT token");
//		}
//	}
//
//	public void validateJwtToken(String jwtToken) {
//		if (jwtToken == null || jwtToken.trim().isEmpty()) {
//			throw new JwtException("Invalid Authorization key: Token is null or empty.");
//		}
//		try {
//			Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(jwtToken);
//		} catch (MalformedJwtException e) {
//			throw new JwtException("Malformed Authorization key: Invalid JWT token.");
//		} catch (ExpiredJwtException e) {
//			throw new JwtException("Expired Authorization key: JWT token has expired.");
//		} catch (UnsupportedJwtException e) {
//			throw new JwtException("Unsupported Authorization key: JWT token type is unsupported.");
//		} catch (SecurityException e) {
//			throw new JwtException("Invalid Authorization key: Signature validation failed.");
//		} catch (IllegalArgumentException e) {
//			throw new JwtException("Malformed Authorization key: JWT claims string is empty.");
//		} catch (Exception e) {
//			throw new JwtException("Authorization key validation failed due to an unexpected error.");
//		}
//	}
//
//	public String getUsernameFromToken(String token) {
//		return parseToken(token).getSubject();
//	}
//
//	public Map<String, Object> getClaims(String jwtToken) {
//		Map<String, Object> claimsMap = new HashMap<>();
//		Claims claims = parseToken(jwtToken);
//		claimsMap.putAll(claims);
//		return claimsMap;
//	}
//
//	public boolean isTokenExpired(String jwtToken) {
//		return parseToken(jwtToken).getExpiration().before(new Date());
//	}
//
//	public Date getIssuedAtDate(String jwtToken) {
//		return parseToken(jwtToken).getIssuedAt();
//	}
//
//	public boolean isTokenvalid(String token) {
//		return parseToken(token).getExpiration().after(new Date());
//	}
//
//	public String getClaimsAsJson(String token) {
//		return new Gson().toJson(parseToken(token));
//	}
//
//	public boolean hasRole(String token, String role) {
//		Claims claims = parseToken(token);
//		List<String> roles = (List<String>) claims.get("roles");
//		return roles != null && roles.contains(role);
//	}
//
//	public Object getClaimFromToken(String token, String claimKey) {
//		return parseToken(token).get(claimKey);
//	}
//
//	public String refreshToken(String token) {
//		Claims claims = parseToken(token);
//		return generateTokenfromUsername(claims, claims.getSubject(), "REFRESH");
//	}
//
//	public Date getTokenExpiry(String token) {
//		return parseToken(token).getExpiration();
//	}
//
//	public long getTokenRemainingSeconds(String jwtToken) {
//		Date expiration = parseToken(jwtToken).getExpiration();
//		long diffMillis = expiration.getTime() - System.currentTimeMillis();
//		return TimeUnit.MILLISECONDS.toSeconds(Math.max(diffMillis, 0));
//	}
//
//	public Map<String, Object> getAllTokenDetails(String token) {
//		Claims claims = parseToken(token);
//		Map<String, Object> tokenDetails = new HashMap<>();
//		tokenDetails.put("subject", claims.getSubject());
//		tokenDetails.put("issuedAt", claims.getIssuedAt());
//		tokenDetails.put("expiration", claims.getExpiration());
//		tokenDetails.put("claims", claims);
//		return tokenDetails;
//	}
//
//	public Object getClaim(String jwtToken, String claimKey) {
//		return getClaims(jwtToken).get(claimKey);
//	}
//
//	public static void main(String[] args) throws Exception {
//
//		RSA_JWTUtils jwtUtility = new RSA_JWTUtils();
//		generateRSAPrivatePublicKeys();
//
//		String subject = "testUser";
//		Map<String, Object> claims = new HashMap<>();
//		claims.put("roles", List.of("USER", "ADMIN"));
//
//		String token = jwtUtility.generateTokenfromUsername(claims, subject, "LOGIN");
//		log.info("Generated Token: {}", token);
//		log.info("Username from Token: {}", jwtUtility.getUsernameFromToken(token));
//		log.info("Claims as JSON: {}", jwtUtility.getClaimsAsJson(token));
//		log.info("Is Token Valid? {}", jwtUtility.isTokenvalid(token));
//		log.info("Has ADMIN Role? {}", jwtUtility.hasRole(token, "ADMIN"));
//		log.info("Has claims key: {}", jwtUtility.getClaimFromToken(token, "roles"));
//
//		String refreshedToken = jwtUtility.refreshToken(token);
//		log.info("Refreshed Token: {}", refreshedToken);
//		log.info("getClaimsAsJson as JSON: {}", jwtUtility.getClaimsAsJson(refreshedToken));
//		log.info("Is Refreshed Token Valid? {}", jwtUtility.isTokenvalid(refreshedToken));
//		log.info("JWT Token Expiry: {}", jwtUtility.getTokenExpiry(refreshedToken));
//
//		Map<String, Object> tokenDetails = jwtUtility.getAllTokenDetails(refreshedToken);
//		log.info("getAllTokenDetails: {}", tokenDetails);
//	}
//}