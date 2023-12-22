package com.enigma.D_Distance_Mobile.dto.request;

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
    private String judul;
    private String idDistributor;
    private Long jumlahTagihan;
    private LocalDateTime tanggalTagihan;
    private LocalDate tanggalJatuhTempo;
    private String otp;
}
