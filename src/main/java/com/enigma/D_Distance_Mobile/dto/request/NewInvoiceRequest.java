package com.enigma.D_Distance_Mobile.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NewInvoiceRequest {
    private MultipartFile invoice;
    @NotBlank(message = "judul is required")
    private String judul;
    @NotBlank(message = "id distributor is required")
    private String idDistributor;
    @NotNull(message = "jumlah tagihan is required")
    @Min(value = 1, message = "quantity must be greater than 0")
    private Long jumlahTagihan;
//    @NotNull(message = "tanggal tagihan is required")
    private LocalDate tanggalTagihan;
//    @NotBlank(message = "tanggal jatuh tempo is required")
    private LocalDate tanggalJatuhTempo;
    @NotBlank(message = "otp is required")
    private String otp;
}
