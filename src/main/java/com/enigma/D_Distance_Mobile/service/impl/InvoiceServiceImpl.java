package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EColorNotif;
import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.InvoiceRepository;
import com.enigma.D_Distance_Mobile.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {
    private final OtpService otpService;
    private final EmailService emailService;
    private final InvoiceRepository invoiceRepository;
    private final FileService fileService;
    private final MerchantService merchantService;
    private final DistributorService distributorService;
    private final InterestService interestService;
    private final PaymentService paymentService;
    private final ActivityLogService activityLogService;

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
        log.info("id: "+request.getIdDistributor());
        Interest interestResponse = interestService.findById();

        Invoice invoice = Invoice.builder()
                .title(request.getJudul())
                .merchant(merchant)
                .distributor(distributor)
                .totalAmount(request.getJumlahTagihan())
                .waktuPengajuan(request.getTanggalTagihan())
                .dueDate(request.getTanggalJatuhTempo())
                .physicalInvoice(fileInvoice)
                .interest(interestResponse.getValue())
                .approval(EInstallemnt.DALAM_PROSES)
                .build();
        invoiceRepository.saveAndFlush(invoice);

        //create notif aplication
        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .dateTime(LocalDateTime.now())
                .title("Pengajuan invoice " + invoice.getApproval())
                .desc("Pengajuan invoice " + invoice.getId() + " dari " + merchant.getName() + " " + invoice.getApproval())
                .eColorNotif(EColorNotif.YELLOW)
                .build();
        activityLogService.create(activityLogRequest, distributor.getUserCredential());

        //Send notif email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(distributor.getUserCredential().getEmail());
        mailMessage.setSubject("Pengajuan invoice " + invoice.getApproval());
        mailMessage.setText("Pengajuan invoice " + invoice.getId() + " dari " + merchant.getName() + " " + invoice.getApproval());
        emailService.sendEmail(mailMessage);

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

    @Override
    public List<InvoiceResponse> getAll() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        if(userCredential.getRole() == ERole.ROLE_MERCHANT){
            Merchant merchant = merchantService.findByUser(userCredential);
            List<Invoice> invoices = invoiceRepository.findAllByMerchant(merchant);
            return invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
        } else if (userCredential.getRole() == ERole.ROLE_DISTRIBUTOR) {
            Merchant merchant = merchantService.findByUser(userCredential);
            List<Invoice> invoices = invoiceRepository.findAllByMerchant(merchant);
            return invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
        }

        List<Invoice> invoices = invoiceRepository.findAll();
        return invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InvoiceResponse updateById(UpdateInvoiceRequest request) {
//        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
//        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
//        }

        Invoice invoice = getInvoiceById(request.getId());
        invoice.setApproval(request.getInstallemnt());
        invoice.setApprovalDate(LocalDate.now());
        invoice.setRejection(request.getAlasanPenolakan());
        invoiceRepository.save(invoice);

        //create notif aplication
        EColorNotif eColorNotif = EColorNotif.YELLOW;
        if(invoice.getApproval() == EInstallemnt.DITERIMA){
            eColorNotif = EColorNotif.GREEN;
        } else if (invoice.getApproval() == EInstallemnt.DITOLAK){
            eColorNotif = EColorNotif.RED;
        }
        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .dateTime(LocalDateTime.now())
                .title("Pengajuan invoice " + invoice.getApproval())
                .desc("Pengajuan invoice " + invoice.getId() + " ke Danamon " + invoice.getApproval())
                .eColorNotif(eColorNotif)
                .build();
        activityLogService.create(activityLogRequest, invoice.getMerchant().getUserCredential());

        //Send notif email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(invoice.getMerchant().getUserCredential().getEmail());
        mailMessage.setSubject("Pengajuan invoice " + invoice.getApproval());
        mailMessage.setText("Pengajuan invoice " + invoice.getId() + " ke Danamon " + invoice.getApproval());
        emailService.sendEmail(mailMessage);

        return mapToResponse(invoice);
    }

    @Override
    public InvoiceResponse getById(String id) {
        Invoice invoice = getInvoiceById(id);
        return mapToResponse(invoice);
    }

    @Override
    public InvoiceResponse cekTagihanBulanan(CekTagihanBulananRequest request) {
        Invoice invoice = getInvoiceById(request.getId());
        Double pembayaran = (double) (invoice.getTotalAmount()/request.getTenor());
        Double sisaHutang = Double.valueOf(invoice.getTotalAmount());
        List<Double> bunga = new ArrayList<>();
        Double totalBunga = 0.0;
        for (int i = 0; i < request.getTenor(); i++) {
            sisaHutang-=pembayaran;
            bunga.add(sisaHutang*(invoice.getInterest()/100)/12);
            totalBunga +=bunga.get(i);
        }
        Double pemabyaranPerBulan =  pembayaran+totalBunga/request.getTenor();


        InvoiceResponse invoiceResponse = mapToResponse(invoice);
        invoiceResponse.setBayarPerBulan(pemabyaranPerBulan);
        invoiceResponse.setGrandTotal(pemabyaranPerBulan*12);
        return invoiceResponse;
    }

    @Override
    public InvoiceResponse updateTenor(UpdateTenorRequest request) {
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        Invoice invoice = getInvoiceById(request.getId());
        Double pembayaran = (double) (invoice.getTotalAmount()/request.getTenor());
        Double sisaHutang = Double.valueOf(invoice.getTotalAmount());
        List<Double> bunga = new ArrayList<>();
        Double totalBunga = 0.0;
        for (int i = 0; i < request.getTenor(); i++) {
            sisaHutang-=pembayaran;
            bunga.add(sisaHutang*(invoice.getInterest()/100)/12);
            totalBunga +=bunga.get(i);
        }
        Double pemabyaranPerBulan =  pembayaran+totalBunga/request.getTenor();
        LocalDate jatuhTempo = invoice.getDueDate().plusDays(7);
        sisaHutang = Double.valueOf(invoice.getTotalAmount());
        for (int i = 0; i < request.getTenor(); i++) {
            sisaHutang-=pembayaran;
            Payment payment = Payment.builder()
                    .invoice(invoice)
                    .amount(pemabyaranPerBulan)
                    .status(false)
                    .jatuhTempo(jatuhTempo)
                    .sisaHutang(sisaHutang)
                    .build();
            paymentService.create(payment);
            jatuhTempo=jatuhTempo.plusDays(30);
        }
        InvoiceResponse invoiceResponse = mapToResponse(invoice);
        invoiceResponse.setTanggalJatuhTempoPayment(invoice.getDueDate().plusDays(7).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        invoiceResponse.setBayarPerBulan(pemabyaranPerBulan);

        return invoiceResponse;
    }

    private Invoice getInvoiceById(String id){
        return invoiceRepository.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "invoice not found")
        );
    }

    private Long hitungPenolakan(LocalDateTime waktuPengajuan){
        LocalDateTime parsedDateTime = LocalDateTime.parse(waktuPengajuan.toString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        LocalDateTime sesudah8Hari = parsedDateTime.plusDays(8);

        return ChronoUnit.DAYS.between(LocalDateTime.now(), sesudah8Hari);
    }

    private InvoiceResponse mapToResponse(Invoice invoice){
        String fileInvoice = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/invoice/")
                .path(invoice.getId())
                .path("/fileInvoice")
                .toUriString();
        String approval = "";
        if (invoice.getApprovalDate()==null){
            approval=null;
        }else {
            approval=invoice.getApprovalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }

        return InvoiceResponse.builder()
                .id(invoice.getId())
                .judul(invoice.getTitle())
                .fileInvoice(fileInvoice)
                .status(invoice.getApproval().name())
                .namaToko(invoice.getMerchant().getName())
                .namaDistributor(invoice.getDistributor().getName())
                .tanggalTagihan(invoice.getWaktuPengajuan().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .otomatisReject(hitungPenolakan(invoice.getWaktuPengajuan()))
                .jumlahTagihan(invoice.getTotalAmount())
                .tanggalJatuhTempo(invoice.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .rejection(invoice.getRejection())
                .approvalDate(approval)
                .build();
    }

//    @Scheduled(cron = "0 0 0 * * ?")
//    public void rejectionInvoice(){
//        List<Invoice> invoices = invoiceRepository.findAll();
//        invoices.forEach(invoice -> {
//            if(hitungPenolakan(invoice.getWaktuPengajuan()) == 0){
//            }
//        });
//    }
}
