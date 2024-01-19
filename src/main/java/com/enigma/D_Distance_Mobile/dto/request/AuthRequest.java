package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequest {
    @NotBlank(message = "email is required")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$", message = "invalid email")
    private String email;
    @NotBlank(message = "password is required")
    @Size(min = 6, message = "must be greater than 6 character")
    private String password;
    @NotBlank(message = "pin is required")
    @Size(min = 6, message = "must be greater than 6 character")
    private String pin;
    @NotBlank(message = "address is required")
    private String addres;
    @NotBlank(message = "phone number is required")
    @Size(min = 10, max = 13, message = "Must be between 10 and 13 character")
    private String phoneNumber;
    @NotBlank(message = "pan is required")
    private String pan;
    @NotBlank(message = "name is required")
    private String name;
}
