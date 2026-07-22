package com.secure.keygen.service;

import com.secure.keygen.model.GeneratedKey;

/**
 * Service contract for generating "regular" secure random keys
 * (alphanumeric + symbol strings).
 */
public interface RegularKeyService {

    /**
     * Generates a single secure random key of the requested length.
     *
     * @param sequenceNumber a 1-based index identifying this key among a batch
     * @param length         desired length of the key in characters
     * @return a populated {@link GeneratedKey}
     */
    GeneratedKey generate(int sequenceNumber, int length);
}
