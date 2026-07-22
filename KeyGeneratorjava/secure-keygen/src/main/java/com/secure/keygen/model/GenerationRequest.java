package com.secure.keygen.model;

import com.secure.keygen.enums.KeyType;

/**
 * POJO capturing the parameters of a single generation request made by the
 * user: what type of key/hash to produce, how many, and the type-specific
 * configuration (length/bit-size/algorithm/input text).
 */
public class GenerationRequest {

    private KeyType keyType;
    private int count;
    private int regularKeyLength;
    private int aesKeySizeBits;
    private int rsaKeySizeBits;
    private String hashAlgorithmName;
    private String plainTextInput;

    public GenerationRequest() {
    }

    public KeyType getKeyType() {
        return keyType;
    }

    public void setKeyType(KeyType keyType) {
        this.keyType = keyType;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getRegularKeyLength() {
        return regularKeyLength;
    }

    public void setRegularKeyLength(int regularKeyLength) {
        this.regularKeyLength = regularKeyLength;
    }

    public int getAesKeySizeBits() {
        return aesKeySizeBits;
    }

    public void setAesKeySizeBits(int aesKeySizeBits) {
        this.aesKeySizeBits = aesKeySizeBits;
    }

    public int getRsaKeySizeBits() {
        return rsaKeySizeBits;
    }

    public void setRsaKeySizeBits(int rsaKeySizeBits) {
        this.rsaKeySizeBits = rsaKeySizeBits;
    }

    public String getHashAlgorithmName() {
        return hashAlgorithmName;
    }

    public void setHashAlgorithmName(String hashAlgorithmName) {
        this.hashAlgorithmName = hashAlgorithmName;
    }

    public String getPlainTextInput() {
        return plainTextInput;
    }

    public void setPlainTextInput(String plainTextInput) {
        this.plainTextInput = plainTextInput;
    }

    @Override
    public String toString() {
        return "GenerationRequest{" +
                "keyType=" + keyType +
                ", count=" + count +
                ", regularKeyLength=" + regularKeyLength +
                ", aesKeySizeBits=" + aesKeySizeBits +
                ", rsaKeySizeBits=" + rsaKeySizeBits +
                ", hashAlgorithmName='" + hashAlgorithmName + '\'' +
                '}';
    }
}
