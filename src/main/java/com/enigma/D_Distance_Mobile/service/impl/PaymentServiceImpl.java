package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.dto.request.PaymnetPinRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdatePaymentRequest;
import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.entity.Payment;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.PaymentRepository;
import com.enigma.D_Distance_Mobile.service.PaymentService;
import com.enigma.D_Distance_Mobile.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserService userService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PaymentResponse create(Payment payment) {
        paymentRepository.saveAndFlush(payment);
        return mapToResponse(payment);
    }

    @Override
    public PaymentResponse update(UpdatePaymentRequest request) {

        return null;
    }

    @Override
    public void sendOtp(PaymnetPinRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        log.info("id"+userCredential.getId());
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
