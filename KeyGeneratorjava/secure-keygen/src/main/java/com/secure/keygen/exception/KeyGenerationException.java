package com.secure.keygen.exception;

/**
 * Custom checked exception thrown when a cryptographic key, key pair,
 * or hash cannot be generated (e.g. unsupported algorithm on the running JVM).
 */
public class KeyGenerationException extends Exception {

    public KeyGenerationException(String message) {
        super(message);
    }

    public KeyGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
