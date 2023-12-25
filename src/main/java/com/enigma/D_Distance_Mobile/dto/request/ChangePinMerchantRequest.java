package com.enigma.D_Distance_Mobile.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePinMerchantRequest {
    private String otp;
    private String oldPin;
    private String newPin;
    private String confirmPin;
}
