package com.identityengine.engine.data.enums;

/**
 * How HTTP credentials are formed from the offering {@code api_key} field.
 * For {@link #BASIC}, store either raw {@code clientId:clientSecret} or the same pair already
 * Base64-encoded (see {@link com.identityengine.engine.services.sms.SmsAuthorizationHeaders#basicAuthorization(String)}).
 */
public enum SmsAuthScheme {
    BASIC,
    API_KEY,
    BEARER
}
