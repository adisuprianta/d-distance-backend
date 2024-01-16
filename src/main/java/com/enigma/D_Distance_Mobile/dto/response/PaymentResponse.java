package com.enigma.D_Distance_Mobile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    private String id;
    private String namaToko;
    private String namaDistributor;
    private Double sisaTagihan;
    private Double tagihan;
    private String tanggalFaktur;
    private Boolean statusPembayaran;
    private String tanggalPembayaran;
    private Integer paymentTo;
    private Integer paymentAmount;

}
