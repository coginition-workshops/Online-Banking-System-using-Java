package com.mishra;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

	private static final int ITERATIONS = 65536;
	private static final int KEY_LENGTH = 256;
	private static final int SALT_LENGTH = 16;
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

	public static String hashPassword(String password) {
		try {
			SecureRandom random = new SecureRandom();
			byte[] salt = new byte[SALT_LENGTH];
			random.nextBytes(salt);
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			byte[] hash = factory.generateSecret(spec).getEncoded();
			spec.clearPassword();
			String saltBase64 = Base64.getEncoder().encodeToString(salt);
			String hashBase64 = Base64.getEncoder().encodeToString(hash);
			return saltBase64 + ":" + hashBase64;
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new RuntimeException("Error hashing password", e);
		}
	}

	public static boolean verifyPassword(String password, String storedHash) {
		try {
			String[] parts = storedHash.split(":");
			if (parts.length != 2) {
				return false;
			}
			byte[] salt = Base64.getDecoder().decode(parts[0]);
			byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			byte[] actualHash = factory.generateSecret(spec).getEncoded();
			spec.clearPassword();
			if (actualHash.length != expectedHash.length) {
				return false;
			}
			int diff = 0;
			for (int i = 0; i < actualHash.length; i++) {
				diff |= actualHash[i] ^ expectedHash[i];
			}
			return diff == 0;
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new RuntimeException("Error verifying password", e);
		}
	}
}
