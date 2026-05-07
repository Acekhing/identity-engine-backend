package com.identityengine.engine.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.hubtel")
public class HubtelSmsProperties {

    /** Hubtel programmable SMS send endpoint (production uses smsc.hubtel.com). */
    private String sendUrl = "https://smsc.hubtel.com/v1/messages/send";

    /** Request delivery receipts when supported by the route. */
    private boolean registeredDelivery = false;
}
