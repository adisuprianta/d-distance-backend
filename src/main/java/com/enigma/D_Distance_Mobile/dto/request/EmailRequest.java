package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmailRequest {
    @NotBlank(message = "email is required")
    @Pattern(regexp = "^[a-zA-Z0-9_]+[a-zA-Z0-9_.]*@[a-zA-Z0-9]+([.][a-zA-Z]+)+$",message = "invalid email")
    private String email;
}
