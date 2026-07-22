package com.secure.keygen.service;

import com.secure.keygen.enums.KeyType;
import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.GeneratedKey;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Default implementation of {@link SymmetricKeyService}, backed by
 * {@link javax.crypto.KeyGenerator} using the AES algorithm.
 */
public class SymmetricKeyServiceImpl implements SymmetricKeyService {

    private final SecureRandom secureRandom;

    public SymmetricKeyServiceImpl(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    @Override
    public GeneratedKey generate(int sequenceNumber, int keySizeBits) throws KeyGenerationException {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(keySizeBits, secureRandom);
            SecretKey secretKey = keyGenerator.generateKey();
            String encoded = Base64.getEncoder().encodeToString(secretKey.getEncoded());
            return new GeneratedKey(sequenceNumber, encoded, KeyType.SYMMETRIC, keySizeBits);
        } catch (NoSuchAlgorithmException e) {
            throw new KeyGenerationException("Unable to generate AES key: algorithm not available", e);
        }
    }
}
