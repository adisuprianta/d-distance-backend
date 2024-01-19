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
public class ChangePasswordDistributorRequest {
    @NotBlank(message = "otp is required")
    private String otp;
    @NotBlank(message = "old password is required")
    @Size(min = 8, message = "must be greater than 8 character")
    private String oldPassword;
    @NotBlank(message = "new password is required")
    @Size(min = 8, message = "must be greater than 8 character")
    private String newPassword;
    @NotBlank(message = "confirm password is required")
    @Size(min = 8, message = "must be greater than 8 character")
    private String confirmPassword;
}
