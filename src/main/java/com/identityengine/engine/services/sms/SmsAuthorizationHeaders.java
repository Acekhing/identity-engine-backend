package com.identityengine.engine.services.sms;

import com.identityengine.engine.data.enums.SmsAuthScheme;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class SmsAuthorizationHeaders {

    private SmsAuthorizationHeaders() {
    }

    /**
     * Value for the {@code Authorization} HTTP header when {@link SmsAuthScheme#BASIC} is used.
     * <ul>
     *   <li>If {@code apiKey} is already standard Base64 (e.g. pre-encoded {@code clientId:clientSecret}),
     *       uses {@code Basic } + that value unchanged.</li>
     *   <li>Otherwise, if it contains {@code ':'}, treats it as raw {@code clientId:clientSecret} and uses
     *       {@code Basic } + Base64(UTF-8 bytes).</li>
     *   <li>Otherwise encodes the whole string as UTF-8 to Base64 (single-secret fallback).</li>
     * </ul>
     */
    public static String basicAuthorization(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("apiKey must be non-empty for BASIC auth");
        }
        String trimmed = apiKey.trim();

        if (isAlreadyStandardBase64(trimmed)) {
            return "Basic " + trimmed;
        }
        if (trimmed.indexOf(':') >= 0) {
            return "Basic " + Base64.getEncoder().encodeToString(trimmed.getBytes(StandardCharsets.UTF_8));
        }
        return "Basic " + Base64.getEncoder().encodeToString(trimmed.getBytes(StandardCharsets.UTF_8));
    }

    /** True when {@code s} decodes successfully with the JDK standard Base64 decoder (non-empty result). */
    private static boolean isAlreadyStandardBase64(String s) {
        try {
            byte[] decoded = Base64.getDecoder().decode(s);
            return decoded.length > 0;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /**
     * Builds the {@code Authorization} header value for supported schemes, or {@code null} when the
     * scheme does not use this header (e.g. {@link SmsAuthScheme#API_KEY}).
     */
    public static String authorizationHeaderValue(SmsSendRequest request) {
        return switch (request.authScheme()) {
            case BASIC -> basicAuthorization(request.apiKey());
            case BEARER -> {
                if (request.apiKey() == null || request.apiKey().isBlank()) {
                    throw new IllegalArgumentException("apiKey must be non-empty for BEARER auth");
                }
                yield "Bearer " + request.apiKey().trim();
            }
            case API_KEY -> null;
        };
    }
}
