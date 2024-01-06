package com.enigma.D_Distance_Mobile.service;

import com.enigma.D_Distance_Mobile.dto.request.PaymnetPinRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdatePaymentRequest;
import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.entity.Payment;

public interface PaymentService {
    PaymentResponse create(Payment payment);
    PaymentResponse update(UpdatePaymentRequest request);
    void sendOtp (PaymnetPinRequest request);
}
