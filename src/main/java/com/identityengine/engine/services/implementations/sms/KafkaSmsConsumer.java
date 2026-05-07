package com.identityengine.engine.services.implementations.sms;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.SmsLog;
import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.dtos.sms.SmsEvent;
import com.identityengine.engine.services.interfaces.ISmsProvider;
import com.identityengine.engine.services.sms.SmsSendRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaSmsConsumer {

    private final SmsProviderFactory smsProviderFactory;
    private final IUnitOfWork unitOfWork;

    @Value("${app.sms.default-sender-id:}")
    private String defaultSenderId;

    @KafkaListener(topics = "otp.send", groupId = "identity-engine-sms")
    @Transactional
    public void consumeOtpSendEvent(SmsEvent event) {
        log.info("Consumed SMS event from Kafka → phone: {}, provider: {}", event.getPhone(), event.getProvider());

        Optional<SmsProviderOffering> offeringOpt = Optional.ofNullable(event.getOfferingId())
                .flatMap(id -> unitOfWork.getSmsProviderOfferingRepository().findById(id));

        String status = "SENT";
        SmsProviderOffering offering = null;
        if (offeringOpt.isEmpty()) {
            status = "FAILED";
            log.error("SMS event missing or unknown offering id: {}", event.getOfferingId());
        } else {
            offering = offeringOpt.get();
            if (!offering.isEnabled()) {
                status = "FAILED";
                log.error("SMS offering {} is disabled; cannot send", offering.getId());
            } else if (defaultSenderId == null || defaultSenderId.isBlank()) {
                status = "FAILED";
                log.error("app.sms.default-sender-id is not configured; cannot send SMS");
            } else {
                try {
                    ISmsProvider providerImpl = smsProviderFactory.getProvider(offering.getProvider().name());
                    SmsSendRequest request = new SmsSendRequest(
                            event.getPhone(),
                            event.getOtp(),
                            offering.getAuthScheme(),
                            offering.getApiKey(),
                            defaultSenderId.trim());
                    providerImpl.sendOtp(request);
                    log.info("OTP sent successfully via {} to {}", offering.getProvider(), event.getPhone());
                } catch (Exception e) {
                    status = "FAILED";
                    log.error(
                            "Failed to send OTP via {} to {}: {}",
                            offering.getProvider(),
                            event.getPhone(),
                            e.getMessage());
                }
            }
        }

        try {
            Client client = unitOfWork.getClientRepository().findById(event.getClientId()).orElse(null);
            if (client != null) {
                SmsLog smsLog = new SmsLog();
                smsLog.setPhone(event.getPhone());
                smsLog.setProvider(event.getProvider());
                smsLog.setStatus(status);
                smsLog.setClient(client);
                if ("SENT".equals(status) && offering != null) {
                    smsLog.setChargeAmountGhs(offering.getPricePerSms());
                    smsLog.setSmsProviderOffering(
                            unitOfWork.getSmsProviderOfferingRepository().getReferenceById(offering.getId()));
                }
                unitOfWork.getSmsLogRepository().save(smsLog);
            }
        } catch (Exception e) {
            log.error("Failed to persist SMS log: {}", e.getMessage());
        }
    }
}
