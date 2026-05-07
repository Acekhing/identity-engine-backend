package com.identityengine.engine.dtos.sms.hubtel;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request body for {@code POST /v1/messages/send} (Hubtel SMSC). Property names match Hubtel's API / .NET SDK.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record HubtelSendMessagePayload(
        @JsonProperty("From") String from,
        @JsonProperty("To") String to,
        @JsonProperty("Content") String content,
        @JsonProperty("RegisteredDelivery") boolean registeredDelivery) {}
