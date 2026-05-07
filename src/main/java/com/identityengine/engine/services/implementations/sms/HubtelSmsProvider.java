package com.identityengine.engine.services.implementations.sms;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.identityengine.engine.config.HubtelSmsProperties;
import com.identityengine.engine.data.enums.SmsAuthScheme;
import com.identityengine.engine.dtos.sms.hubtel.HubtelSendMessagePayload;
import com.identityengine.engine.services.interfaces.ISmsProvider;
import com.identityengine.engine.services.sms.SmsAuthorizationHeaders;
import com.identityengine.engine.services.sms.SmsSendRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class HubtelSmsProvider implements ISmsProvider {

    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;
    private final HubtelSmsProperties hubtelSmsProperties;

    @Override
    public void sendOtp(SmsSendRequest request) {
        if (request.authScheme() != SmsAuthScheme.BASIC) {
            throw new IllegalArgumentException(
                    "Hubtel SMS requires BASIC authentication on the offering (store clientId:clientSecret or pre-encoded Base64 in apiKey).");
        }

        String authorization = SmsAuthorizationHeaders.authorizationHeaderValue(request);
        if (authorization == null) {
            throw new IllegalStateException("Hubtel BASIC Authorization header could not be built");
        }

        String from = request.senderId() != null ? request.senderId().trim() : "";
        if (from.isEmpty()) {
            throw new IllegalStateException("app.sms.default-sender-id must be set for Hubtel From");
        }

        String to = normalizeDestination(request.phone());
        String content = formatOtpMessage(request.otp());

        HubtelSendMessagePayload payload = new HubtelSendMessagePayload(
                from,
                to,
                content,
                hubtelSmsProperties.isRegisteredDelivery());

        final String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize Hubtel SMS payload", e);
        }

        RestClient client = restClientBuilder.build();

        ResponseEntity<String> response;
        try {
            response = client.post()
                    .uri(hubtelSmsProperties.getSendUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .body(json)
                    .retrieve()
                    .toEntity(String.class);
        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "Hubtel SMS failed: HTTP "
                            + e.getStatusCode().value()
                            + " — "
                            + e.getResponseBodyAsString(StandardCharsets.UTF_8),
                    e);
        }

        if (!response.getStatusCode().equals(HttpStatus.CREATED)) {
            throw new IllegalStateException(
                    "Hubtel SMS unexpected status: " + response.getStatusCode() + " — " + response.getBody());
        }

        log.info("Hubtel SMS accepted (HTTP 201) for To ending {}", maskPhone(to));
    }

    private static String formatOtpMessage(String otp) {
        if (otp == null || otp.isBlank()) {
            throw new IllegalArgumentException("OTP content must not be empty");
        }
        return "Your verification code is: " + otp.trim();
    }

    /** Hubtel expects E.164 (e.g. +233244675897). Minimal cleanup only. */
    private static String normalizeDestination(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number must not be empty");
        }
        String p = phone.trim().replace(" ", "");
        if (!p.startsWith("+")) {
            throw new IllegalArgumentException(
                    "Hubtel requires international format (E.164). Include country code with leading +, e.g. +233XXXXXXXXX");
        }
        // Ghana (+233): remove a single national trunk 0 immediately after the country code.
        // e.g. +2330244675897 → +233244675897; +233244675897 unchanged.
        if (p.startsWith("+2330") && p.length() > "+2330".length()) {
            p = "+233" + p.substring(5);
        }
        return p;
    }

    private static String maskPhone(String e164) {
        if (e164 == null || e164.length() < 5) {
            return "****";
        }
        return "…" + e164.substring(e164.length() - 4);
    }

    @Override
    public String getProviderName() {
        return "HUBTEL";
    }
}
