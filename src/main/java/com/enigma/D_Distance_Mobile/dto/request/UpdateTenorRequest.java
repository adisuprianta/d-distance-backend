package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateTenorRequest {
    @NotBlank(message = "id is required")
    private String id;
    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be greater than 0")
    @Max(value = 12, message = "quantity must be less than 12")
    private Integer tenor;
    @NotBlank(message = "otp is required")
    private String otp;
}
