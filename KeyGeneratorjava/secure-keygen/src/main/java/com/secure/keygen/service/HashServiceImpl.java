package com.secure.keygen.service;

import com.secure.keygen.enums.HashAlgorithm;
import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.HashResult;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Default implementation of {@link HashService}, backed by
 * {@link java.security.MessageDigest}. A fresh cryptographically random
 * salt is generated per call and combined with the input before hashing,
 * which defends against precomputed (rainbow table) attacks.
 */
public class HashServiceImpl implements HashService {

    private static final int SALT_LENGTH_BYTES = 16;

    private final SecureRandom secureRandom;

    public HashServiceImpl(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    @Override
    public HashResult generate(int sequenceNumber, String input, HashAlgorithm algorithm)
            throws KeyGenerationException {
        try {
            String salt = generateSaltHex();
            MessageDigest digest = MessageDigest.getInstance(algorithm.getAlgorithmName());
            digest.update(salt.getBytes());
            byte[] hashedBytes = digest.digest(input.getBytes());
            String hashValue = bytesToHex(hashedBytes);

            return new HashResult(sequenceNumber, input, salt, hashValue, algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new KeyGenerationException(
                    "Unable to generate hash: algorithm " + algorithm.getAlgorithmName() + " not available", e);
        }
    }

    private String generateSaltHex() {
        byte[] saltBytes = new byte[SALT_LENGTH_BYTES];
        secureRandom.nextBytes(saltBytes);
        return bytesToHex(saltBytes);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
