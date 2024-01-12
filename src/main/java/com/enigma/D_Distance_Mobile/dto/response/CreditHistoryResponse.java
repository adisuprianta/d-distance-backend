package com.enigma.D_Distance_Mobile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreditHistoryResponse {
    private String idInvoice;
    private String tanggalTerakhirBayar;
    private double totalPembayaran;
}
