package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.authflow.*;

public interface IAuthFlowService {

    InitiateAuthResponseDto initiateAuth(InitiateAuthDto dto);

    OtpDispatchResponseDto submitPhone(SubmitPhoneDto dto);

    VerifyOtpResponseDto verifyOtp(VerifyOtpDto dto);

    OtpDispatchResponseDto resendOtp(ResendOtpDto dto);
}
