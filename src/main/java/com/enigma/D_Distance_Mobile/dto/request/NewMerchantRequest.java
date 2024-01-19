package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NewMerchantRequest {
    @NotBlank(message = "email is required")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$", message = "invalid email")
    private String email;
    @NotBlank(message = "password is required")
    @Size(min = 8, message = "must be greater than 8 character")
    private String password;
    @NotNull(message = "enabled is required")
    private Boolean enabled;
    @NotBlank(message = "name is required")
    private String name;
    @NotBlank(message = "address is required")
    private String address;
    @NotBlank(message = "pan is required")
    private String pan;
    @NotBlank(message = "phone number is required")
    @Size(min = 10, max = 13, message = "Must be between 10 and 13 character")
    private String phoneNumber;
    @NotNull(message = "balance is required")
    @Min(value = 1, message = "quantity must be greater than 0")
    private Long balance;
}
