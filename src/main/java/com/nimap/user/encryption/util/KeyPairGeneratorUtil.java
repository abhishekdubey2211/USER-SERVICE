package com.nimap.user.encryption.util;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.RSAKeyGenParameterSpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class KeyPairGeneratorUtil {

	private static final Logger logger = LoggerFactory.getLogger(KeyPairGeneratorUtil.class);

	private static final int RSA_KEY_SIZE = 4096;
	private static final String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-512AndMGF1Padding";
	private static final String HASH_ALGORITHM = "SHA-512";
	private static final BigInteger RSA_PUBLIC_EXPONENT = RSAKeyGenParameterSpec.F4;
	private static final int MAX_DECRYPT_SIZE = (RSA_KEY_SIZE / 8) - 114;
	private static final long KEY_ROTATION_HOURS = 24;
	private static final int MAX_OPERATIONS_PER_MINUTE = 1000;

	private final ReentrantReadWriteLock keyLock = new ReentrantReadWriteLock();
	private final SecureRandom secureRandom;
	private volatile KeyPair keyPair;
	private volatile Instant keyGenerationTime;
	private volatile String cachedPublicKeyFingerprint;
	private volatile String cachedBase64PublicKey;

	private final long[] operationTimestamps = new long[MAX_OPERATIONS_PER_MINUTE];
	private volatile int operationIndex = 0;

	public KeyPairGeneratorUtil() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		this.secureRandom = initializeSecureRandom();
		rotateKeyPair();
		logger.info("KeyPairGeneratorUtil initialized with 4096-bit RSA keys");
	}

	private SecureRandom initializeSecureRandom() throws NoSuchAlgorithmException {
		try {
			String[] algorithms = { "NativePRNGBlocking", "NativePRNG", "SHA1PRNG" };

			for (String algorithm : algorithms) {
				try {
					SecureRandom sr = SecureRandom.getInstance(algorithm);
					sr.nextBytes(new byte[64]);
					logger.debug("Using SecureRandom algorithm: {}", algorithm);
					return sr;
				} catch (NoSuchAlgorithmException e) {
					logger.debug("SecureRandom algorithm {} not available", algorithm);
				}
			}

			SecureRandom sr = SecureRandom.getInstanceStrong();
			sr.nextBytes(new byte[64]);
			return sr;

		} catch (Exception e) {
			logger.error("Failed to initialize SecureRandom", e);
			throw new NoSuchAlgorithmException("Unable to initialize secure random number generator", e);
		}
	}

	private KeyPair generateStrongKeyPair() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		try {
			KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
			RSAKeyGenParameterSpec spec = new RSAKeyGenParameterSpec(RSA_KEY_SIZE, RSA_PUBLIC_EXPONENT);
			keyGen.initialize(spec, secureRandom);
			KeyPair newKeyPair = keyGen.generateKeyPair();
			validateKeyPair(newKeyPair);
			logger.info("Generated new RSA key pair with {}-bit strength", RSA_KEY_SIZE);
			return newKeyPair;
		} catch (Exception e) {
			logger.error("Failed to generate RSA key pair", e);
			throw new NoSuchAlgorithmException("Failed to generate RSA key pair", e);
		}
	}

	private void validateKeyPair(KeyPair keyPair) throws GeneralSecurityException {
		if (keyPair == null || keyPair.getPrivate() == null || keyPair.getPublic() == null) {
			throw new GeneralSecurityException("Invalid key pair generated");
		}

		try {
			String testData = "security-test-" + System.nanoTime();
			String encrypted = encryptWithPublicKey(testData, keyPair.getPublic());
			String decrypted = decryptWithPrivateKey(encrypted, keyPair.getPrivate());

			if (!testData.equals(decrypted)) {
				throw new GeneralSecurityException("Key pair validation failed: encryption/decryption mismatch");
			}
		} catch (Exception e) {
			throw new GeneralSecurityException("Key pair validation failed", e);
		}
	}

	public void rotateKeyPair() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.writeLock().lock();
		try {
			clearSensitiveData();
			this.keyPair = generateStrongKeyPair();
			this.keyGenerationTime = Instant.now();
			this.cachedPublicKeyFingerprint = computePublicKeyFingerprint();
			this.cachedBase64PublicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
			logger.info("Key pair rotated successfully");
		} finally {
			keyLock.writeLock().unlock();
		}
	}

	public boolean shouldRotateKeys() {
		keyLock.readLock().lock();
		try {
			return keyGenerationTime == null
					|| ChronoUnit.HOURS.between(keyGenerationTime, Instant.now()) >= KEY_ROTATION_HOURS;
		} finally {
			keyLock.readLock().unlock();
		}
	}

	private void checkAndRotateKeys() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		if (shouldRotateKeys()) {
			logger.info("Automatic key rotation triggered");
			rotateKeyPair();
		}
	}

	private void enforceRateLimit() throws SecurityException {
		long currentTime = System.currentTimeMillis();
		synchronized (operationTimestamps) {
			operationTimestamps[operationIndex] = currentTime;
			operationIndex = (operationIndex + 1) % MAX_OPERATIONS_PER_MINUTE;

			long oldestOperation = operationTimestamps[operationIndex];
			if (oldestOperation > 0 && (currentTime - oldestOperation) < 60000) {
				throw new SecurityException("Rate limit exceeded: too many cryptographic operations");
			}
		}
	}

	public KeyPair getKeyPair() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return this.keyPair;
		} finally {
			keyLock.readLock().unlock();
		}
	}

	public String getPublicKeyFingerprint() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return cachedPublicKeyFingerprint;
		} finally {
			keyLock.readLock().unlock();
		}
	}

	private String computePublicKeyFingerprint() throws NoSuchAlgorithmException {
		MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
		digest.update(keyPair.getPublic().getEncoded());
		digest.update(keyGenerationTime.toString().getBytes(StandardCharsets.UTF_8));
		byte[] hash = digest.digest();
		return Base64.getEncoder().encodeToString(hash);
	}

	public String decryptPayload(String base64Encrypted)
			throws GeneralSecurityException, NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		enforceRateLimit();
		validateInput(base64Encrypted, "Encrypted payload");

		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return decryptWithPrivateKey(base64Encrypted, keyPair.getPrivate());
		} finally {
			keyLock.readLock().unlock();
		}
	}

	private String decryptWithPrivateKey(String base64Encrypted, PrivateKey privateKey)
			throws GeneralSecurityException {
		try {
			byte[] decodedBytes = Base64.getDecoder().decode(base64Encrypted);

			if (decodedBytes.length > RSA_KEY_SIZE / 8) {
				throw new GeneralSecurityException("Encrypted payload too large");
			}

			Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
			OAEPParameterSpec oaepParams = createOAEPParams();
			cipher.init(Cipher.DECRYPT_MODE, privateKey, oaepParams);

			byte[] decryptedBytes = cipher.doFinal(decodedBytes);
			String result = new String(decryptedBytes, StandardCharsets.UTF_8);

			Arrays.fill(decodedBytes, (byte) 0);
			Arrays.fill(decryptedBytes, (byte) 0);

			logger.debug("Successfully decrypted payload of {} bytes", result.length());
			return result;

		} catch (Exception e) {
			logger.error("Decryption failed", e);
			throw new GeneralSecurityException("Failed to decrypt payload", e);
		}
	}

	public String getBase64PublicKey() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return cachedBase64PublicKey;
		} finally {
			keyLock.readLock().unlock();
		}
	}

	public boolean isKeyPairValid() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return keyPair != null && keyPair.getPrivate() != null && keyPair.getPublic() != null
					&& keyGenerationTime != null;
		} finally {
			keyLock.readLock().unlock();
		}
	}

	public String encryptPayload(String plaintext, PublicKey publicKey) throws GeneralSecurityException {
		enforceRateLimit();
		validateInput(plaintext, "Plaintext");

		if (plaintext.getBytes(StandardCharsets.UTF_8).length > MAX_DECRYPT_SIZE) {
			throw new GeneralSecurityException(
					"Plaintext too large for RSA encryption. Maximum: " + MAX_DECRYPT_SIZE + " bytes");
		}

		return encryptWithPublicKey(plaintext, publicKey);
	}

	private String encryptWithPublicKey(String plaintext, PublicKey publicKey) throws GeneralSecurityException {
		try {
			Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
			OAEPParameterSpec oaepParams = createOAEPParams();
			cipher.init(Cipher.ENCRYPT_MODE, publicKey, oaepParams);

			byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
			byte[] encryptedBytes = cipher.doFinal(plaintextBytes);
			String result = Base64.getEncoder().encodeToString(encryptedBytes);

			Arrays.fill(plaintextBytes, (byte) 0);
			Arrays.fill(encryptedBytes, (byte) 0);

			return result;

		} catch (Exception e) {
			logger.error("Encryption failed", e);
			throw new GeneralSecurityException("Failed to encrypt payload", e);
		}
	}

	private OAEPParameterSpec createOAEPParams() {
		return new OAEPParameterSpec("SHA-512", "MGF1", MGF1ParameterSpec.SHA512, PSource.PSpecified.DEFAULT);
	}

	private void validateInput(String input, String inputName) {
		if (input == null) {
			throw new IllegalArgumentException(inputName + " cannot be null");
		}
		if (input.trim().isEmpty()) {
			throw new IllegalArgumentException(inputName + " cannot be empty");
		}
		if (inputName.contains("base64") || inputName.contains("Encrypted")) {
			try {
				Base64.getDecoder().decode(input);
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException(inputName + " is not valid base64", e);
			}
		}
	}

	private void clearSensitiveData() {
		cachedPublicKeyFingerprint = null;
		cachedBase64PublicKey = null;
	}

	@PreDestroy
	public void cleanup() {
		logger.info("Cleaning up KeyPairGeneratorUtil");
		clearSensitiveData();
		synchronized (operationTimestamps) {
			Arrays.fill(operationTimestamps, 0);
		}
		logger.info("KeyPairGeneratorUtil cleanup completed");
	}

	public KeyPairInfo getKeyPairInfo() throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
		keyLock.readLock().lock();
		try {
			checkAndRotateKeys();
			return new KeyPairInfo(keyGenerationTime, RSA_KEY_SIZE, cachedPublicKeyFingerprint, shouldRotateKeys());
		} finally {
			keyLock.readLock().unlock();
		}
	}

	public static class KeyPairInfo {
		private final Instant generationTime;
		private final int keySize;
		private final String fingerprint;
		private final boolean shouldRotate;

		public KeyPairInfo(Instant generationTime, int keySize, String fingerprint, boolean shouldRotate) {
			this.generationTime = generationTime;
			this.keySize = keySize;
			this.fingerprint = fingerprint;
			this.shouldRotate = shouldRotate;
		}

		public Instant getGenerationTime() {
			return generationTime;
		}

		public int getKeySize() {
			return keySize;
		}

		public String getFingerprint() {
			return fingerprint;
		}

		public boolean shouldRotate() {
			return shouldRotate;
		}
	}

	public static void main(String[] args) {
		// Start Spring context
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.register(KeyPairGeneratorUtil.class);
		context.refresh();

		// Get the KeyPairGeneratorUtil bean
		KeyPairGeneratorUtil keyUtil = context.getBean(KeyPairGeneratorUtil.class);

		try {
			// Display the Base64 encoded public key
			String publicKeyBase64 = keyUtil.getBase64PublicKey();
			System.out.println("Public Key (Base64):\n" + publicKeyBase64);

			// Display the fingerprint
			String fingerprint = keyUtil.getPublicKeyFingerprint();
			System.out.println("\nPublic Key Fingerprint:\n" + fingerprint);

			// Encrypt and decrypt a sample message
			String originalMessage = "HelloSecureWorld123";
			String encrypted = keyUtil.encryptPayload(originalMessage, keyUtil.getKeyPair().getPublic());
			System.out.println("\nEncrypted:\n" + encrypted);

			String decrypted = keyUtil.decryptPayload(encrypted);
			System.out.println("\nDecrypted:\n" + decrypted);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
	}
}
