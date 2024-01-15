package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.PaymentPinRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdatePaymentRequest;
import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.entity.Payment;

import java.util.List;

public interface PaymentService {
    PaymentResponse create(Payment payment);
    PaymentResponse monthlyPayment(UpdatePaymentRequest request);
    void sendOtp (PaymentPinRequest request);
    List<PaymentResponse> getAllByInvoice(String id);
//    List<PaymentResponse> getRiwayatCicilan;
    PaymentResponse findById(String id);
    PaymentResponse payTheRemainingBill(UpdatePaymentRequest request);
}
