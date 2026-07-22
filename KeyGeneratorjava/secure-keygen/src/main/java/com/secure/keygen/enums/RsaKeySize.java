package com.secure.keygen.enums;

/**
 * Supported RSA asymmetric key sizes, in bits.
 */
public enum RsaKeySize {
    BITS_2048(2048),
    BITS_3072(3072),
    BITS_4096(4096);

    private final int bits;

    RsaKeySize(int bits) {
        this.bits = bits;
    }

    public int getBits() {
        return bits;
    }
}
