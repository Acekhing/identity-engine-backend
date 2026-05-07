package com.identityengine.engine.exceptions;

/**
 * Thrown when a client supplies an API key that does not exist in the system.
 * Maps to HTTP 401 (not 404) to avoid looking like a missing route.
 */
public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException() {
        super("Invalid API key");
    }
}
