package com.secure.keygen.service;

import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.GeneratedKey;

/**
 * Service contract for generating symmetric (AES) cryptographic keys.
 */
public interface SymmetricKeyService {

    /**
     * Generates a single AES key of the given size.
     *
     * @param sequenceNumber a 1-based index identifying this key among a batch
     * @param keySizeBits    AES key size in bits (128, 192, or 256)
     * @return a populated {@link GeneratedKey} whose value is Base64-encoded
     * @throws KeyGenerationException if the AES algorithm or key size is unavailable
     */
    GeneratedKey generate(int sequenceNumber, int keySizeBits) throws KeyGenerationException;
}
