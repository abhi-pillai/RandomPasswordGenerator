package com.secure.keygen.enums;

/**
 * Supported message digest algorithms for hash generation.
 */
public enum HashAlgorithm {
    SHA_256("SHA-256"),
    SHA_512("SHA-512");

    private final String algorithmName;

    HashAlgorithm(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }
}
