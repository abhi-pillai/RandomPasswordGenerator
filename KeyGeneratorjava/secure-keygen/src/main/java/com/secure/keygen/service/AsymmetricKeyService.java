package com.secure.keygen.service;

import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.KeyPairResult;

/**
 * Service contract for generating asymmetric (RSA) cryptographic key pairs.
 */
public interface AsymmetricKeyService {

    /**
     * Generates a single RSA public/private key pair of the given size.
     *
     * @param sequenceNumber a 1-based index identifying this pair among a batch
     * @param keySizeBits    RSA key size in bits (2048, 3072, or 4096)
     * @return a populated {@link KeyPairResult} with Base64-encoded keys
     * @throws KeyGenerationException if the RSA algorithm is unavailable
     */
    KeyPairResult generate(int sequenceNumber, int keySizeBits) throws KeyGenerationException;
}
