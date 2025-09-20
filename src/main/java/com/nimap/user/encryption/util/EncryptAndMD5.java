package com.nimap.user.encryption.util;

import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Base64;

@Component
public class EncryptAndMD5 {

	@Value("${security.aes.secret-key}")
	private String AES_SECRET_KEY;

	// Encrypt plain password using AES (same as frontend)
	private  String encryptAES(String plainText) {
		SecretKeySpec key;
		try {
			key = new SecretKeySpec(AES_SECRET_KEY.getBytes("UTF-8"), "AES");
			Cipher cipher = Cipher.getInstance("AES");
			cipher.init(Cipher.ENCRYPT_MODE, key);
			byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
			return Base64.getEncoder().encodeToString(encryptedBytes); // must be same format used in frontend
		} catch (Exception e) {
			e.printStackTrace();
		}
		return plainText;
	}

	// Generate MD5 hash from input string
	private String md5(String input)  {
		try {
		MessageDigest md = MessageDigest.getInstance("MD5");
		byte[] digest = md.digest(input.getBytes("UTF-8"));
		StringBuilder sb = new StringBuilder();
		for (byte b : digest) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return input;
	}

	public String encryptAndMD5(String input) {
		return md5(encryptAES(input));
	}
	
	// Validate password: Encrypt input, hash it, and compare with stored
	public  boolean validatePassword(String inputPassword, String storedHash) throws Exception {
		String aesEncrypted = encryptAES(inputPassword); // same AES encryption as frontend
		String hashedEncrypted = md5(aesEncrypted); // MD5 of AES string
		return hashedEncrypted.equalsIgnoreCase(storedHash);
	}

//	public static void main(String[] args) throws Exception {
//		String inputPassword = "Strong@123";
//		String storedHash = "e47b0508aee52568b07dc308eb61755c"; // MD5 of AES("Test123!") using same key
//
//		boolean match = validatePassword(inputPassword, storedHash);
//		System.out.println("Password Match? " + match);
//	}
}