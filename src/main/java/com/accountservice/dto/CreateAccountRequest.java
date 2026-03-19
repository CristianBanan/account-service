package com.accountservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.accountservice.config.AppConstants;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAccountRequest {
    @NotBlank(message = AppConstants.VALIDATION_NAME_REQUIRED)
    @Size(min = 2, max = 255, message = AppConstants.VALIDATION_NAME_SIZE)
    private String name;

    @NotBlank(message = AppConstants.VALIDATION_EMAIL_REQUIRED)
    @Email(message = AppConstants.VALIDATION_EMAIL_INVALID)
    private String email;
}
