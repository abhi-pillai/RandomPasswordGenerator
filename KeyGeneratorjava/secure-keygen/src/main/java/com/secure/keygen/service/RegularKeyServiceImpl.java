package com.secure.keygen.service;

import com.secure.keygen.enums.KeyType;
import com.secure.keygen.model.GeneratedKey;

import java.security.SecureRandom;

/**
 * Default implementation of {@link RegularKeyService}. Produces random
 * strings drawn from uppercase letters, lowercase letters, digits, and
 * symbols, using a cryptographically secure random source
 * ({@link SecureRandom}). At least one character from each category is
 * guaranteed when the requested length allows it, and the final result
 * is shuffled so the guaranteed characters do not sit in predictable
 * positions.
 */
public class RegularKeyServiceImpl implements RegularKeyService {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}<>?";
    private static final String ALL_CHARS = UPPER + LOWER + DIGITS + SYMBOLS;

    private final SecureRandom secureRandom;

    public RegularKeyServiceImpl(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    @Override
    public GeneratedKey generate(int sequenceNumber, int length) {
        String value = generateRandomString(length);
        return new GeneratedKey(sequenceNumber, value, KeyType.REGULAR, length * 8);
    }

    private String generateRandomString(int length) {
        StringBuilder builder = new StringBuilder(length);

        if (length >= 4) {
            builder.append(UPPER.charAt(secureRandom.nextInt(UPPER.length())));
            builder.append(LOWER.charAt(secureRandom.nextInt(LOWER.length())));
            builder.append(DIGITS.charAt(secureRandom.nextInt(DIGITS.length())));
            builder.append(SYMBOLS.charAt(secureRandom.nextInt(SYMBOLS.length())));
        }

        while (builder.length() < length) {
            builder.append(ALL_CHARS.charAt(secureRandom.nextInt(ALL_CHARS.length())));
        }

        return shuffle(builder.toString());
    }

    private String shuffle(String input) {
        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = secureRandom.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}
