package com.enigma.D_Distance_Mobile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InvoiceResponse {
    private String id;
    private String judul;
    private String fileInvoice;
    private String fileInvoiceMobile;
    private String status;
    private String namaToko;
    private String namaDistributor;
    private String tanggalTagihan;
    private String tanggalJatuhTempo;
    private String tanggalJatuhTempoPayment;
    private Long jumlahTagihan;
    private String rejection;
    private Long otomatisReject;
    private String approvalDate;
    private Double  bayarPerBulan;
    private Double grandTotal;
    private Boolean statusPembayaran;
    private Boolean statusTenor;
    private Integer jumlahPayment;
    private Integer jumlahDiBayar;
    private Integer bunga;

}
