package com.secure.keygen.model;

import com.secure.keygen.enums.KeyType;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Plain Old Java Object (POJO) representing a single generated key result,
 * used for REGULAR and SYMMETRIC key types.
 */
public class GeneratedKey {

    private int sequenceNumber;
    private String value;
    private KeyType keyType;
    private int bitLength;
    private LocalDateTime generatedAt;

    public GeneratedKey() {
        this.generatedAt = LocalDateTime.now();
    }

    public GeneratedKey(int sequenceNumber, String value, KeyType keyType, int bitLength) {
        this.sequenceNumber = sequenceNumber;
        this.value = value;
        this.keyType = keyType;
        this.bitLength = bitLength;
        this.generatedAt = LocalDateTime.now();
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public KeyType getKeyType() {
        return keyType;
    }

    public void setKeyType(KeyType keyType) {
        this.keyType = keyType;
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
        if (!(o instanceof GeneratedKey)) return false;
        GeneratedKey that = (GeneratedKey) o;
        return sequenceNumber == that.sequenceNumber
                && bitLength == that.bitLength
                && Objects.equals(value, that.value)
                && keyType == that.keyType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequenceNumber, value, keyType, bitLength);
    }

    @Override
    public String toString() {
        return "GeneratedKey{" +
                "sequenceNumber=" + sequenceNumber +
                ", keyType=" + keyType +
                ", bitLength=" + bitLength +
                ", value='" + value + '\'' +
                ", generatedAt=" + generatedAt +
                '}';
    }
}
