package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.CekTagihanBulananRequest;
import com.enigma.D_Distance_Mobile.dto.request.NewInvoiceRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateInvoiceRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdateTenorRequest;
import com.enigma.D_Distance_Mobile.dto.response.CreditHistoryResponse;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.entity.Invoice;
import org.springframework.core.io.Resource;

import java.util.List;

public interface InvoiceService {
    InvoiceResponse create(NewInvoiceRequest request);
    void sendOtp();
    Resource getInvoice(String id);
    String getInvoiceMobile(String id);

    List<InvoiceResponse> getAll();
    List<InvoiceResponse> getAllByMerchant(String id);
    List<InvoiceResponse> getAllByDistributor(String id);
    InvoiceResponse updateById(UpdateInvoiceRequest request);
    InvoiceResponse getById(String id);
    Invoice findById(String id);
    InvoiceResponse cekTagihanBulanan(CekTagihanBulananRequest request);
    InvoiceResponse updateTenor(UpdateTenorRequest request);
    List<CreditHistoryResponse> getCreditHistory();

}
