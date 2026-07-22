package com.secure.keygen.enums;

/**
 * Represents the category of key/value that the application can generate.
 */
public enum KeyType {
    REGULAR("Regular Secure Random Key"),
    SYMMETRIC("Symmetric Cryptographic Key (AES)"),
    ASYMMETRIC("Asymmetric Cryptographic Key Pair (RSA)"),
    HASH("Hash Value (SHA-256 / SHA-512)");

    private final String displayName;

    KeyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
