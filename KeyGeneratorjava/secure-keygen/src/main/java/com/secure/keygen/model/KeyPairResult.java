package com.secure.keygen.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * POJO representing a single generated asymmetric (RSA) key pair,
 * with both keys encoded as Base64 strings for display/storage.
 */
public class KeyPairResult {

    private int sequenceNumber;
    private String publicKeyBase64;
    private String privateKeyBase64;
    private int bitLength;
    private LocalDateTime generatedAt;

    public KeyPairResult() {
        this.generatedAt = LocalDateTime.now();
    }

    public KeyPairResult(int sequenceNumber, String publicKeyBase64, String privateKeyBase64, int bitLength) {
        this.sequenceNumber = sequenceNumber;
        this.publicKeyBase64 = publicKeyBase64;
        this.privateKeyBase64 = privateKeyBase64;
        this.bitLength = bitLength;
        this.generatedAt = LocalDateTime.now();
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getPublicKeyBase64() {
        return publicKeyBase64;
    }

    public void setPublicKeyBase64(String publicKeyBase64) {
        this.publicKeyBase64 = publicKeyBase64;
    }

    public String getPrivateKeyBase64() {
        return privateKeyBase64;
    }

    public void setPrivateKeyBase64(String privateKeyBase64) {
        this.privateKeyBase64 = privateKeyBase64;
    }

    public int getBitLength() {
        return bitLength;
    }

    public void setBitLength(int bitLength) {
        this.bitLength = bitLength;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KeyPairResult)) return false;
        KeyPairResult that = (KeyPairResult) o;
        return sequenceNumber == that.sequenceNumber
                && bitLength == that.bitLength
                && Objects.equals(publicKeyBase64, that.publicKeyBase64)
                && Objects.equals(privateKeyBase64, that.privateKeyBase64);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequenceNumber, publicKeyBase64, privateKeyBase64, bitLength);
    }

    @Override
    public String toString() {
        return "KeyPairResult{" +
                "sequenceNumber=" + sequenceNumber +
                ", bitLength=" + bitLength +
                ", publicKeyBase64='" + publicKeyBase64 + '\'' +
                ", generatedAt=" + generatedAt +
                '}';
    }
}
