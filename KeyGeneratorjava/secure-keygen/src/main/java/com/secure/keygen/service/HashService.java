package com.secure.keygen.service;

import com.secure.keygen.enums.HashAlgorithm;
import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.HashResult;

/**
 * Service contract for generating salted hash values from an input string.
 */
public interface HashService {

    /**
     * Generates a single salted hash of the given input.
     *
     * @param sequenceNumber a 1-based index identifying this hash among a batch
     * @param input          the plain text to hash
     * @param algorithm      the digest algorithm to use
     * @return a populated {@link HashResult}
     * @throws KeyGenerationException if the requested algorithm is unavailable
     */
    HashResult generate(int sequenceNumber, String input, HashAlgorithm algorithm) throws KeyGenerationException;
}
