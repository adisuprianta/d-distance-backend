package com.enigma.D_Distance_Mobile.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResetPinPasswordRequest {
    private String otp;
    private String email;
}
