package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.request.PaymentPinRequest;
import com.enigma.D_Distance_Mobile.dto.request.UpdatePaymentRequest;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.dto.response.PaymentResponse;
import com.enigma.D_Distance_Mobile.entity.Invoice;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.entity.Payment;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.PaymentRepository;
import com.enigma.D_Distance_Mobile.service.*;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    @Value("${spring.mail.username}")
    private String formMail;
    private final MerchantService merchantService;
    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final OtpService otpService;
//    private final InvoiceService invoiceService;
    private final ActivityLogService activityLogService;
    private final ValidationUtil validationUtil;
    private final KonstanService konstanService;
//    @Value("${app.d-distance.konstan}")
//    private Double kons;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PaymentResponse create(Payment payment) {
        paymentRepository.saveAndFlush(payment);
        return mapToResponse(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PaymentResponse monthlyPayment(UpdatePaymentRequest request) {
        try {
            validationUtil.validate(request);
            Payment payment = getById(request.getId());
            payment.setStatus(true);
            payment.setTanggalBayar(LocalDate.now());
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserCredential userCredential = (UserCredential) authentication.getPrincipal();
            Merchant merchant = merchantService.findByUser(userCredential);
            if (merchant.getBalance()-payment.getAmount()<0){
                throw new ResponseStatusException(HttpStatus.CONFLICT,"balance is not enough");
            }
            paymentRepository.save(payment);
            merchantService.updateBalance(userCredential, payment.getAmount());

            ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                    .userCredential(userCredential)
                    .title("Payment")
                    .eTopicActivity(ETopicActivity.PAYMENT)
                    .build();
            activityLogService.create(activityLogRequest);

            return mapToResponse(payment);
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
        }
    }

    @Override
    public void sendOtp(PaymentPinRequest request) {
        validationUtil.validate(request);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Integer time = 5;
        String otp = otpService.createOtp(userCredential,time);
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(userCredential.getEmail());
        mailMessage.setSubject("This Is Otp");
        mailMessage.setText("Your OTP Insurance Request: "
                + otp);
        emailService.sendEmail(mailMessage);
    }

    @Override
    public List<PaymentResponse> getAllByInvoice(String id) {
        LocalDate currentDate = LocalDate.now();
        List<Payment> payments = paymentRepository.findAll();
        List<Payment> collect = payments.stream()
                .filter(payment ->
                        payment.getInvoice().getId().equals(id) &&
                                (payment.getStatus() || (ChronoUnit.DAYS.between(currentDate, payment.getJatuhTempo()) <= 30)
                                )
                ).sorted(Comparator.comparing(Payment::getJatuhTempo).reversed())
                .toList();
        return collect.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public PaymentResponse findById(String id) {
        Payment payment = getById(id);
        return mapToResponse(payment);
    }

    @Override
    public PaymentResponse payTheRemainingBill(UpdatePaymentRequest request) {
        validationUtil.validate(request);
        Payment payment = getById(request.getId());
        Double kons = konstanService.findOne().getValue();
        Double total = kons*payment.getBunga();
        List<Payment> payments = paymentRepository.findAllByInvoice(payment.getInvoice());
        payments.forEach(payment1 -> {
            if (!payment1.getStatus()){
                payment.setStatus(true);
                payment.setTanggalBayar(LocalDate.now());
                paymentRepository.save(payment);
            }
        });
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        merchantService.updateBalance(userCredential, total);
        return mapToResponse(payment);
    }


    public Payment getById(String id){
        return paymentRepository.findById(id).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found")
        );
    }

    private PaymentResponse mapToResponse(Payment payment) {
        Boolean statusPembayaran = Optional.ofNullable(payment.getTanggalBayar())
                .map(date ->date.isBefore(payment.getJatuhTempo()))
                .orElse(null);
        return PaymentResponse.builder()
                .id(payment.getId())
                .namaToko(payment.getInvoice().getMerchant().getName())
                .namaDistributor(payment.getInvoice().getDistributor().getName())
                .tanggalPembayaran(payment.getTanggalBayar()==null?null:payment.getTanggalBayar().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .tagihan(payment.getAmount())
                .statusPembayaran(statusPembayaran)
                .paymentTo(payment.getPaymentTo())
                .paymentAmount(payment.getPaymentAmount())
                .sisaTagihan(payment.getSisaHutang()-payment.getAmount())
                .tanggalFaktur(payment.getJatuhTempo().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }
}
