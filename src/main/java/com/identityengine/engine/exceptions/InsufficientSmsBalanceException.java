package com.identityengine.engine.exceptions;

/**
 * Thrown when the owning developer account cannot cover one OTP SMS at the effective provider rate.
 */
public class InsufficientSmsBalanceException extends RuntimeException {

    public static final String PUBLIC_MESSAGE =
            "Sorry, we couldn't proceed with your request. Try again in few minutes.";

    public InsufficientSmsBalanceException() {
        super(PUBLIC_MESSAGE);
    }
}
