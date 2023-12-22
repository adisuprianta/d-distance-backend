package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.dto.request.NewInvoiceRequest;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.InvoiceRepository;
import com.enigma.D_Distance_Mobile.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final OtpService otpService;
    private final EmailService emailService;
    private final InvoiceRepository invoiceRepository;
    private final FileService fileService;
    private final MerchantService merchantService;
    private final DistributorService distributorService;
    private final InterestService interestService;

    @Value("${spring.mail.username}")
    private String formMail;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InvoiceResponse create(NewInvoiceRequest request) {
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        String fileInvoice = fileService.createFile(request.getInvoice());
        Merchant merchant = merchantService.findByUser(userCredential);
        Distributor distributor = distributorService.getDistributorById(request.getIdDistributor());
        Interest interest = interestService.findAll();

        Invoice invoice = Invoice.builder()
                .title(request.getJudul())
                .merchant(merchant)
                .distributor(distributor)
                .totalAmount(request.getJumlahTagihan())
                .waktuPengajuan(request.getTanggalTagihan())
                .dueDate(request.getTanggalJatuhTempo())
                .physicalInvoice(fileInvoice)
                .interest(interest.getValue())
                .approval(EInstallemnt.DALAM_PROSES)
                .build();
        invoiceRepository.saveAndFlush(invoice);
        return mapToResponse(invoice);
    }

    @Override
    public void sendOtp() {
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
    public Resource getInvoice(String id) {
        Invoice invoice = getInvoiceById(id);
        return fileService.urlImage(invoice.getPhysicalInvoice());
    }

    private Invoice getInvoiceById(String id){
        return invoiceRepository.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "invoice not found")
        );
    }

    private InvoiceResponse mapToResponse(Invoice invoice){
        String fileInvoice = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/invoice/")
                .path(invoice.getId())
                .path("/fileInvoice")
                .toUriString();

        return InvoiceResponse.builder()
                .id(invoice.getId())
                .judul(invoice.getTitle())
                .fileInvoice(fileInvoice)
                .status(invoice.getApproval().name())
                .namaToko(invoice.getMerchant().getName())
                .namaDistributor(invoice.getDistributor().getName())
                .tanggalTagihan(invoice.getWaktuPengajuan().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .jumlahTagihan(invoice.getTotalAmount())
                .tanggalJatuhTempo(invoice.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .rejection(invoice.getRejection())
                .build();
    }
}
