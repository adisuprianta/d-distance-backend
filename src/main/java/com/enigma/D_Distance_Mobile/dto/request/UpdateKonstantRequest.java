package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.DecimalMin;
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
public class UpdateKonstantRequest {
    @NotBlank(message = "id is required")
    private String id;
    @NotNull(message = "value is required")
    @DecimalMin(value = "0.01", message = "value must be greater than 0.01")
    private Double value;
}
