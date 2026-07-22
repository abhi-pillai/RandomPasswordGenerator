package com.secure.keygen.enums;

/**
 * Supported AES symmetric key sizes, in bits.
 */
public enum AesKeySize {
    BITS_128(128),
    BITS_192(192),
    BITS_256(256);

    private final int bits;

    AesKeySize(int bits) {
        this.bits = bits;
    }

    public int getBits() {
        return bits;
    }
}
