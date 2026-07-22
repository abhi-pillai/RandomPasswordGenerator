package com.secure.keygen.service;

import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.KeyPairResult;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Default implementation of {@link AsymmetricKeyService}, backed by
 * {@link java.security.KeyPairGenerator} using the RSA algorithm.
 */
public class AsymmetricKeyServiceImpl implements AsymmetricKeyService {

    private final SecureRandom secureRandom;

    public AsymmetricKeyServiceImpl(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    @Override
    public KeyPairResult generate(int sequenceNumber, int keySizeBits) throws KeyGenerationException {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(keySizeBits, secureRandom);
            KeyPair keyPair = keyPairGenerator.generateKeyPair();

            String publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            String privateKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

            return new KeyPairResult(sequenceNumber, publicKeyBase64, privateKeyBase64, keySizeBits);
        } catch (NoSuchAlgorithmException e) {
            throw new KeyGenerationException("Unable to generate RSA key pair: algorithm not available", e);
        }
    }
}
