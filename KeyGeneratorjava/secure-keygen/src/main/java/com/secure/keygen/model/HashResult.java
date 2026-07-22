package com.secure.keygen.model;

import com.secure.keygen.enums.HashAlgorithm;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * POJO representing a single salted hash computation result.
 */
public class HashResult {

    private int sequenceNumber;
    private String originalInput;
    private String salt;
    private String hashValue;
    private HashAlgorithm algorithm;
    private LocalDateTime generatedAt;

    public HashResult() {
        this.generatedAt = LocalDateTime.now();
    }

    public HashResult(int sequenceNumber, String originalInput, String salt,
                       String hashValue, HashAlgorithm algorithm) {
        this.sequenceNumber = sequenceNumber;
        this.originalInput = originalInput;
        this.salt = salt;
        this.hashValue = hashValue;
        this.algorithm = algorithm;
        this.generatedAt = LocalDateTime.now();
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getOriginalInput() {
        return originalInput;
    }

    public void setOriginalInput(String originalInput) {
        this.originalInput = originalInput;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getHashValue() {
        return hashValue;
    }

    public void setHashValue(String hashValue) {
        this.hashValue = hashValue;
    }

    public HashAlgorithm getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(HashAlgorithm algorithm) {
        this.algorithm = algorithm;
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
        if (!(o instanceof HashResult)) return false;
        HashResult that = (HashResult) o;
        return sequenceNumber == that.sequenceNumber
                && Objects.equals(salt, that.salt)
                && Objects.equals(hashValue, that.hashValue)
                && algorithm == that.algorithm;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequenceNumber, salt, hashValue, algorithm);
    }

    @Override
    public String toString() {
        return "HashResult{" +
                "sequenceNumber=" + sequenceNumber +
                ", algorithm=" + algorithm +
                ", salt='" + salt + '\'' +
                ", hashValue='" + hashValue + '\'' +
                ", generatedAt=" + generatedAt +
                '}';
    }
}
