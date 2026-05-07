package com.identityengine.engine.dtos.deposit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateDepositDto {

    @NotNull
    @Positive
    private BigDecimal amount;

    private String currency = "GHS";

    @NotBlank
    private String reference;
}
