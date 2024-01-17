package com.enigma.D_Distance_Mobile.dto.request;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateInvoiceRequest {
    @NotBlank(message = "id is required")
    private String id;
    private String otp;
    private String alasanPenolakan;
    private EInstallemnt installemnt;
}
