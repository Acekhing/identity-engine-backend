package com.identityengine.engine.services.implementations.sms;

import com.identityengine.engine.services.interfaces.ISmsProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SmsProviderFactory {

    private final Map<String, ISmsProvider> providerMap;

    public SmsProviderFactory(List<ISmsProvider> providers) {
        this.providerMap = providers.stream()
                .collect(Collectors.toMap(ISmsProvider::getProviderName, Function.identity()));
    }

    public ISmsProvider getProvider(String providerName) {
        ISmsProvider provider = providerMap.get(providerName);
        if (provider == null) {
            throw new IllegalArgumentException("Unknown SMS provider: " + providerName);
        }
        return provider;
    }
}
