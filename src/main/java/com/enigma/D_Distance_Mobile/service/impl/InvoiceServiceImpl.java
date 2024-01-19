package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.*;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.CreditHistoryResponse;
import com.enigma.D_Distance_Mobile.dto.response.InvoiceResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.InvoiceRepository;
import com.enigma.D_Distance_Mobile.service.*;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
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
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final ValidationUtil validationUtil;
    private final InsuranceService insuranceService;

    @Value("${spring.mail.username}")
    private String formMail;
    private DecimalFormat df = new DecimalFormat("#.##");
    private DecimalFormatSymbols symbols = new DecimalFormatSymbols();


    @Transactional(rollbackFor = Exception.class)
    @Override
    public InvoiceResponse create(NewInvoiceRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Otp is invalid");
        }

        String fileInvoice = fileService.createFile(request.getInvoice());
        Merchant merchant = merchantService.findByUser(userCredential);
        List<Insurance> insurances = insuranceService.getByUser(merchant);
        LocalDateTime waktuPengajuanSekarang = LocalDateTime.now();
        Month bulanSekarang = waktuPengajuanSekarang.getMonth();

        Optional<Insurance> insuranceOptional = insurances
                .stream()
                .filter(insurance -> {
                    // Mendapatkan bulan dari waktu pengajuan
                    Month bulanWaktuPengajuan = insurance.getWaktuPengajuan().getMonth();

                    // Membandingkan bulan
                    return bulanWaktuPengajuan == bulanSekarang;
                })
                .findFirst();
        if (insuranceOptional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "insurance is not available for the current month");
        }

        Distributor distributor = distributorService.getDistributorById(request.getIdDistributor());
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
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .dateTime(LocalDateTime.now())
                .title("Pengajuan invoice " + invoice.getApproval())
                .desc("Pengajuan invoice " + invoice.getId() + " dari " + merchant.getName() + " " + invoice.getApproval())
                .eColorNotif(EColorNotif.YELLOW)
                .build();
        notificationService.create(notificationRequest, distributor.getUserCredential());

        //Send notif email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(distributor.getUserCredential().getEmail());
        mailMessage.setSubject("Pengajuan invoice " + invoice.getApproval());
        mailMessage.setText("Pengajuan invoice " + invoice.getId() + " dari " + merchant.getName() + " " + invoice.getApproval());
        emailService.sendEmail(mailMessage);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Permintaan pengajuan invoice")
                .eTopicActivity(ETopicActivity.INVOICE)
                .build();
        activityLogService.create(activityLogRequest);

        return mapToResponse(invoice);
    }

    @Override
    public void sendOtp() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Integer time = 5;
        String otp = otpService.createOtp(userCredential, time);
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
    public String getInvoiceMobile(String id) {
        Invoice invoice = getInvoiceById(id);
        return fileService.fileContent(invoice.getPhysicalInvoice());
    }

    @Override
    public Page<InvoiceResponse> getAll(SearchRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());
        if(userCredential.getRole().equals(ERole.ROLE_DISTRIBUTOR)){
            Distributor distributor = distributorService.findByUser(userCredential);
            Page<Invoice> invoices = invoiceRepository.findAllByDistributor(distributor,pageable);
            return invoices.map(this::mapToResponse);
        }
        if (userCredential.getRole().equals(ERole.ROLE_MERCHANT)){
            Merchant merchant = merchantService.findByUser(userCredential);
            Page<Invoice> invoices = invoiceRepository.findAllByMerchant(merchant,pageable);
            return invoices.map(this::mapToResponse);
        }
        Page<Invoice> invoices = invoiceRepository.findAll(pageable);
        return invoices.map(this::mapToResponse);
    }

    @Override
    public List<InvoiceResponse> getAllByMerchant(String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        Distributor distributor = distributorService.findByUser(userCredential);
        Merchant merchant = merchantService.findById(id);
        List<Invoice> invoices = invoiceRepository.findAllByMerchantAndDistributorAndApproval(merchant,distributor,EInstallemnt.DITERIMA);
        return invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<InvoiceResponse> getAllByDistributor(String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Merchant merchant = merchantService.findByUser(userCredential);
        Distributor distributor = distributorService.getDistributorById(id);
        List<Invoice> invoices = invoiceRepository.findAllByMerchantAndDistributorAndApproval(merchant,distributor,EInstallemnt.DITERIMA);
        return invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InvoiceResponse updateById(UpdateInvoiceRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Otp is invalid");
        }

        Invoice invoice = getInvoiceById(request.getId());
        invoice.setApproval(request.getInstallemnt());
        invoice.setApprovalDate(LocalDate.now());
        invoice.setRejection(request.getAlasanPenolakan());
        invoice.setApprovalDate(LocalDate.now().plusDays(7));
        invoiceRepository.save(invoice);

        //create notif aplication
        EColorNotif eColorNotif = EColorNotif.YELLOW;
        if (invoice.getApproval() == EInstallemnt.DITERIMA) {
            eColorNotif = EColorNotif.GREEN;
        } else if (invoice.getApproval() == EInstallemnt.DITOLAK) {
            eColorNotif = EColorNotif.RED;
        }
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .dateTime(LocalDateTime.now())
                .title("Pengajuan invoice " + invoice.getApproval())
                .desc("Pengajuan invoice " + invoice.getId() + " ke Danamon " + invoice.getApproval())
                .eColorNotif(eColorNotif)
                .build();
        notificationService.create(notificationRequest, invoice.getMerchant().getUserCredential());

        //Send notif email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(invoice.getMerchant().getUserCredential().getEmail());
        mailMessage.setSubject("Pengajuan invoice " + invoice.getApproval());
        mailMessage.setText("Pengajuan invoice " + invoice.getId() + " ke Danamon " + invoice.getApproval());
        emailService.sendEmail(mailMessage);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Persetujuan permintaan pengajuan invoice")
                .eTopicActivity(ETopicActivity.INVOICE)
                .build();
        activityLogService.create(activityLogRequest);

        return mapToResponse(invoice);
    }

    @Override
    public InvoiceResponse getById(String id) {
        Invoice invoice = getInvoiceById(id);
        return mapToResponse(invoice);
    }

    @Override
    public Invoice findById(String id) {
        return getInvoiceById(id);
    }

    @Override
    public InvoiceResponse cekTagihanBulanan(CekTagihanBulananRequest request) {
        validationUtil.validate(request);
        symbols.setDecimalSeparator('.');
        df.setDecimalFormatSymbols(symbols);
        Invoice invoice = getInvoiceById(request.getId());
        double pembayaran = (double) (invoice.getTotalAmount() / request.getTenor());
//        log.info("pe"+pembayaran);
        double sisaHutang = Double.valueOf(invoice.getTotalAmount());
        List<Double> bunga = new ArrayList<>();

        for (int i = 0; i < request.getTenor(); i++) {
            sisaHutang -= pembayaran;
//            log.info("sisa"+sisaHutang);
            bunga.add(Double.valueOf(df.format(sisaHutang * ((double) invoice.getInterest() / 100.0) / 12.0)));
//            log.info("bungaaa"+bunga.get(i));
//            totalBunga += bunga.get(i);
        }
        double totalBunga = bunga.stream().mapToDouble(Double::doubleValue).sum();
//        log.info(String.valueOf(totalBunga));
//        log.info(String.valueOf(totalBunga));
//        log.info(String.valueOf(pembayaran));
        Double pemabyaranPerBulan = Double.valueOf(df.format(pembayaran + totalBunga / request.getTenor()));


        InvoiceResponse invoiceResponse = mapToResponse(invoice);
        invoiceResponse.setBayarPerBulan(pemabyaranPerBulan);
        invoiceResponse.setGrandTotal(pemabyaranPerBulan * request.getTenor());
        return invoiceResponse;
    }

    @Override
    public InvoiceResponse updateTenor(UpdateTenorRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Otp is invalid");
        }
        symbols.setDecimalSeparator('.');
        df.setDecimalFormatSymbols(symbols);
        Invoice invoice = getInvoiceById(request.getId());
        double pembayaran = (double) (invoice.getTotalAmount() / request.getTenor());
        double sisaHutang = Double.valueOf(invoice.getTotalAmount());
        List<Double> bunga = new ArrayList<>();

        for (int i = 0; i < request.getTenor(); i++) {
            sisaHutang -= pembayaran;
            bunga.add(Double.valueOf(df.format(sisaHutang * ((double) invoice.getInterest() / 100.0) / 12.0)));
        }
        double totalBunga = bunga.stream().mapToDouble(Double::doubleValue).sum();
        Double pemabyaranPerBulan = Double.valueOf(df.format(pembayaran + totalBunga / request.getTenor()));

        LocalDate jatuhTempo = invoice.getDueDate().plusDays(7);
        sisaHutang = Double.valueOf(invoice.getTotalAmount());
        for (int i = 0; i < request.getTenor(); i++) {

            Payment payment = Payment.builder()
                    .invoice(invoice)
                    .amount(pemabyaranPerBulan)
                    .paymentTo(i+1)
                    .paymentAmount(request.getTenor())
                    .status(false)
                    .bunga(totalBunga)
                    .jatuhTempo(jatuhTempo)
                    .sisaHutang(sisaHutang)
                    .build();
            paymentService.create(payment);
            sisaHutang -= pembayaran;
            jatuhTempo = jatuhTempo.plusDays(30);
        }
        invoice.setRemainingOccurence(request.getTenor());
        invoice.setInstallment(request.getTenor() > 1);

        InvoiceResponse invoiceResponse = mapToResponse(invoice);
//        invoiceResponse.setTanggalJatuhTempoPayment(invoice.getApprovalDate().plusDays(7).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        invoiceResponse.setBayarPerBulan(pemabyaranPerBulan);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Set Tenor")
                .eTopicActivity(ETopicActivity.INVOICE)
                .build();
        activityLogService.create(activityLogRequest);

        return invoiceResponse;
    }

    @Override
    public List<CreditHistoryResponse> getCreditHistory() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        Distributor distributor = distributorService.findByUser(userCredential);
        List<Invoice> invoices = distributor.getInvoice();

        List<CreditHistoryResponse> creditHistoryResponseList = new ArrayList<>();
        if(!invoices.isEmpty()){
            for (Invoice invoice : invoices){
                double totalPembayaran = 0;
                LocalDate tanggalBayar = LocalDate.now();
                if(!invoice.getPayment().isEmpty()){
                    for(Payment payment:invoice.getPayment()){
                        if(payment.getStatus() == true){
                            tanggalBayar = payment.getTanggalBayar();
                            totalPembayaran += payment.getAmount();
                        }
                    }
                }

                creditHistoryResponseList.add(
                        CreditHistoryResponse.builder()
                                .idInvoice(invoice.getId())
                                .tanggalTerakhirBayar(tanggalBayar.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                .totalPembayaran(totalPembayaran)
                                .build()
                );
            }
        }

        return creditHistoryResponseList;
    }

    private Invoice getInvoiceById(String id) {
        return invoiceRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "invoice not found")
        );
    }

    private Long hitungPenolakan(LocalDate waktuPengajuan) {
        LocalDate sesudah8Hari = waktuPengajuan.plusDays(8);

        return ChronoUnit.DAYS.between(LocalDate.now(), sesudah8Hari);
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        String fileInvoice = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/invoice/")
                .path(invoice.getId())
                .path("/fileInvoice")
                .toUriString();
        String fileInvoiceMobile = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/invoice/")
                .path(invoice.getId())
                .path("/fileInvoice/mobile")
                .toUriString();
        String approval = "";
        if (invoice.getApprovalDate() == null) {
            approval = null;
        } else {
            approval = invoice.getApprovalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        String dueDateAfterApproval=invoice.getDueDateAfterApproval()==null?null:invoice.getDueDateAfterApproval().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        Boolean statusPembayaran = Optional.ofNullable(invoice.getPayment())
                .map(payments ->
                        payments.stream().allMatch(Payment::getStatus)
                )
                .orElse(false);

        Integer jumlahDiBayar = Optional.ofNullable(invoice.getPayment())
                .map(payments ->
                        Math.toIntExact(payments.stream().filter(Payment::getStatus).count())
                ).orElse(0);
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .dueDateAfterApproval(dueDateAfterApproval)
                .judul(invoice.getTitle())
                .fileInvoice(fileInvoice)
                .fileInvoiceMobile(fileInvoiceMobile)
                .status(invoice.getApproval().name())
                .namaToko(invoice.getMerchant().getName())
                .namaDistributor(invoice.getDistributor().getName())
                .tanggalTagihan(invoice.getWaktuPengajuan().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")))
                .otomatisReject(hitungPenolakan(invoice.getWaktuPengajuan()))
                .jumlahTagihan(invoice.getTotalAmount())
                .tanggalJatuhTempo(invoice.getDueDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")))
                .rejection(invoice.getRejection())
                .approvalDate(approval)
                .statusTenor(invoice.getInstallment())
                .jumlahPayment((invoice.getPayment() != null) ? invoice.getPayment().size() : 0)
                .jumlahDiBayar(jumlahDiBayar)
                .statusPembayaran(statusPembayaran)
                .bunga(invoice.getInterest())
                .build();
    }

//    @Scheduled(cron = "0 0 0 * * ?")
//    public void rejectionInvoice(){
//        List<Invoice> invoices = invoiceRepository.findAll();
//        invoices.forEach(invoice -> {
//            if(hitungPenolakan(invoice.getWaktuPengajuan()) == 0){
//                int tenure = hitungAutomaticTenure(invoice);
//            }
//        });
//    }
    public Integer hitungAutomaticTenure(Invoice invoice){
        double sisaSaldo = invoice.getMerchant().getBalance()- (double) invoice.getTotalAmount() /3;
        double persentaseTagihan = invoice.getTotalAmount() / sisaSaldo;

        if (persentaseTagihan <= 0.3) {
            return 3;
        } else {
            double x = invoice.getTotalAmount() / (0.3 * sisaSaldo);

            if (x <= 3) {
                return 3;
            } else if (x <= 6) {
                return 6;
            } else {
                return 12;
            }
        }
    }
}
