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
    @Pattern(regexp = "^[a-zA-Z0-9_]+[a-zA-Z0-9_.]*@[a-zA-Z0-9]+([.][a-zA-Z]+)+$",message = "invalid email")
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
    @Size(min = 11,  message = "must be greater than 11 character")
    private String phoneNumber;
    @NotBlank(message = "pan is required")
    private String pan;
    @NotBlank(message = "name is required")
    private String name;
}
