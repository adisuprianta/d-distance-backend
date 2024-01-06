package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.entity.Payment;
import com.enigma.D_Distance_Mobile.repository.PaymentRepository;
import com.enigma.D_Distance_Mobile.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor

public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PaymentResponse create(Payment payment) {
        paymentRepository.saveAndFlush(payment);
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {


        return PaymentResponse.builder()
                .id(payment.getId())
                .namaToko(payment.getInvoice().getMerchant().getName())
                .namaDistributor(payment.getInvoice().getDistributor().getName())
                .tanggalPembayaran(payment.getTanggalBayar().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .tagihan(payment.getAmount())
                .build();
    }
}
