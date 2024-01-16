package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangePasswordDistributorRequest {
    @NotBlank(message = "otp is required")
    private String otp;

    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
