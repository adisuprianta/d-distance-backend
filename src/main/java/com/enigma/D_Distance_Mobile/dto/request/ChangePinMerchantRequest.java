package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePinMerchantRequest {
    @NotBlank(message = "otp is required")
    private String otp;
    @NotBlank(message = "old pin is required")
    @Size(min = 6, message = "must be greater than 6 character")
    private String oldPin;
    @NotBlank(message = "new pin is required")
    @Size(min = 6, message = "must be greater than 6 character")
    private String newPin;
    @NotBlank(message = "confirm pin is required")
    @Size(min = 6, message = "must be greater than 6 character")
    private String confirmPin;
}
