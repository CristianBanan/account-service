package com.accountservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.accountservice.config.AppConstants;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FundsRequest {
    @NotNull(message = AppConstants.VALIDATION_AMOUNT_REQUIRED)
    @DecimalMin(value = "0.01", message = AppConstants.VALIDATION_AMOUNT_MIN)
    @DecimalMax(value = "999999999.99", message = AppConstants.VALIDATION_AMOUNT_MAX)
    private BigDecimal amount;

    private String description;
}
