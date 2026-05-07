package com.identityengine.engine.dtos.client;

import com.identityengine.engine.data.enums.ClientStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminClientStatusDto {

    @NotNull
    private ClientStatus status;
}
