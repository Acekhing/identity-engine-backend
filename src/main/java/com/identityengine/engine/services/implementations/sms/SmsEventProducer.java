package com.identityengine.engine.services.implementations.sms;

import com.identityengine.engine.dtos.sms.SmsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsEventProducer {

    private final KafkaTemplate<String, SmsEvent> kafkaTemplate;

    public static final String OTP_SEND_TOPIC = "otp.send";

    public void sendOtpEvent(SmsEvent event) {
        log.info("Publishing SMS event to Kafka topic '{}' → phone: {}, provider: {}",
                OTP_SEND_TOPIC, event.getPhone(), event.getProvider());
        kafkaTemplate.send(OTP_SEND_TOPIC, event.getPhone(), event);
    }
}
