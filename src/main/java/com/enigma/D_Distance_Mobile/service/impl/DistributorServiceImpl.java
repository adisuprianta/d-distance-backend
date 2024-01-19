package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.constant.EPayment;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.DistributorRepository;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.*;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistributorServiceImpl implements DistributorService {
    private final ValidationUtil validationUtil;
    private final DistributorRepository distributorRepository;
    private final UserService userService;
    private final BCryptUtil bCryptUtil;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;
    private final UserCredentialRepository userCredentialRepository;
    private final EmailService emailService;
    private final ActivityLogService activityLogService;

    @Value("${spring.mail.username}")
    private String formMail;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DistributorResponse create(NewDistributorRequest request) {
        try {
            log.info("Start createNew");
            validationUtil.validate(request);
            UserCredential userCredential = UserCredential.builder()
                    .email(request.getEmail())
                    .role(ERole.ROLE_DISTRIBUTOR)
                    .iSenabled(request.getEnabled())
                    .build();


            userService.create(userCredential);


            Distributor distributor = Distributor.builder()
                    .userCredential(userCredential)
                    .name(request.getName())
                    .balance(10002339L)
                    .companyId(request.getCompanyId())
                    .phoneNumber(request.getPhoneNumber())
                    .address(request.getAddress())
                    .pan(request.getPan())
                    .build();

            distributorRepository.saveAndFlush(distributor);
            return mapToResponse(distributor);
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "distributor already exist");
        }
    }

    @Override
    public DistributorResponse update(UpdateDistributorRequest request) {
        try {
            validationUtil.validate(request);
            Distributor distributor = distributorRepository.findById(request.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "distributor not found"));
            distributor.setName(request.getName());
            distributor.setAddress(request.getAddress());
            distributor.setPhoneNumber(request.getPhoneNumber());
            distributor.setCompanyId(request.getCompanyId());
            distributor.setPan(request.getPan());
            distributorRepository.saveAndFlush(distributor);

            UpdateUserCredentialRequest updateUserCredentialRequest = UpdateUserCredentialRequest.builder()
                    .enabled(request.getEnabled())
                    .id(distributor.getUserCredential().getId())
                    .email(request.getEmail())
                    .role(ERole.ROLE_DISTRIBUTOR)
                    .build();
            userService.update(updateUserCredentialRequest);

            return mapToResponse(distributor);
        }catch (DataIntegrityViolationException e) {
            log.error("Error update: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "distributor already exist");
        }
    }

    @Override
    public DistributorResponse updateByUser(UpdateUserDistributorRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Distributor distributor = findByUser(userCredential);
        try {
            validationUtil.validate(request);
            distributor.setName(request.getName());
            distributor.setAddress(request.getAddress());
            distributor.setPhoneNumber(request.getPhoneNumber());
            distributor.setCompanyId(request.getCompanyId());
            distributor.setPan(request.getPan());
            distributorRepository.saveAndFlush(distributor);

            UpdateUserCredentialRequest updateUserCredentialRequest = UpdateUserCredentialRequest.builder()
                    .id(distributor.getUserCredential().getId())
                    .email(request.getEmail())
                    .role(ERole.ROLE_DISTRIBUTOR)
                    .build();
            userService.update(updateUserCredentialRequest);

            ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                    .userCredential(userCredential)
                    .title("Update profile")
                    .eTopicActivity(ETopicActivity.DISTRIBUTOR)
                    .build();
            activityLogService.create(activityLogRequest);

            return mapToResponse(distributor);
        }catch (DataIntegrityViolationException e) {
            log.error("Error update: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @Override
    public Page<DistributorResponse> findAll(SearchRequest request) {

        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());
        Page<Distributor> distributors = distributorRepository.findAll(pageable);
        return distributors.map(this::mapToResponse);
    }

    @Override
    public List<DistributorResponse> findAllByUserLogin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!userCredential.getRole().equals(ERole.ROLE_MERCHANT)) throw  new ResponseStatusException(HttpStatus.BAD_REQUEST,"user cannot get distributor");
        List<Distributor> distributorList = distributorRepository.findAll();
        List<Distributor> distributors = distributorList.stream()
                .filter(merchant ->
                        merchant.getInvoice().stream().anyMatch(invoice ->
                                invoice.getMerchant() != null &&
                                        invoice.getMerchant().getUserCredential() != null &&
                                        invoice.getMerchant().getUserCredential().equals(userCredential)
                        )
                )
                .toList();
        return distributors.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public DistributorResponse getById(String id){
        Distributor distributor = distributorRepository
                .findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "distributor not found"));
        return mapToResponse(distributor);
    }

    @Override
    public Distributor getDistributorById(String id) {
        return distributorRepository
                .findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "distributor not found"));
    }

    @Override
    public DistributorResponse getByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Distributor distributor = distributorRepository.findByUserCredential(userCredential).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Distributor not found")
        );
        return mapToResponse(distributor);
    }

    @Override
    public Distributor findByUser(UserCredential userCredential) {
        return distributorRepository.findByUserCredential(userCredential).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Distributor not found")
        );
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
    public void changePassword(ChangePasswordDistributorRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        if(!passwordEncoder.matches(request.getOldPassword(), userCredential.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"The old password is not the same");
        }

        if(!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password and confirm password is not the same");
        }

        userCredential.setPassword(bCryptUtil.hashPassword(request.getNewPassword()));
        userCredentialRepository.save(userCredential);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Change password")
                .eTopicActivity(ETopicActivity.DISTRIBUTOR)
                .build();
        activityLogService.create(activityLogRequest);
    }

    public static String generateRandom(int length, String tipe) {
        // Karakter yang akan digunakan dalam password
        String characters = "";
        if(tipe.equals("PASSWORD")){
            characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
        } else if (tipe.equals("PIN")) {
            characters = "0123456789";
        }

        // Buat objek SecureRandom untuk menghasilkan angka acak yang lebih aman
        SecureRandom random = new SecureRandom();

        // StringBuilder untuk menyusun karakter-karakter acak
        StringBuilder password = new StringBuilder(length);

        // Loop untuk menghasilkan password dengan panjang yang diinginkan
        for (int i = 0; i < length; i++) {
            // Ambil karakter acak dari string characters
            int index = random.nextInt(characters.length());
            char randomChar = characters.charAt(index);

            // Tambahkan karakter acak ke StringBuilder
            password.append(randomChar);
        }

        return password.toString();
    }

    private DistributorResponse mapToResponse(Distributor distributor) {
        Long tagihan = Optional.ofNullable(distributor.getInvoice())
                .map(invoices -> invoices.stream()
                        .mapToLong(Invoice::getTotalAmount)
                        .sum())
                .orElse(0L);
//        EPayment status = distributor.getInvoice().stream().;

        EPayment ePayment = Optional.ofNullable(distributor.getInvoice())
                .map(invoices -> invoices.stream().map(invoice -> {
                    if (EInstallemnt.DITOLAK.equals(invoice.getApproval())) {
                        return EPayment.GAGAL;
                    }

                    Boolean isLatePayment = invoice.getPayment().stream().anyMatch(payment -> {
                        LocalDate tanggalBayar = payment.getTanggalBayar();
                        LocalDate jatuhTempo = payment.getJatuhTempo();

                        // Cek apakah salah satu tanggal null
                        if (tanggalBayar == null || jatuhTempo == null) {
                            return false; // Sesuaikan dengan logika Anda
                        }

                        // Lakukan perbandingan hanya jika keduanya tidak null
                        return tanggalBayar.isAfter(jatuhTempo);
                    });

                    if (isLatePayment) {
                        return EPayment.TIDAK_LANCAR;
                    } else {
                        return EPayment.LANCAR;
                    }
                }).reduce((result1, result2) -> {
                    // Gabungkan hasil dari setiap invoice
                    if (EPayment.GAGAL.equals(result1) || EPayment.GAGAL.equals(result2)) {
                        return EPayment.GAGAL;
                    } else if (EPayment.TIDAK_LANCAR.equals(result1) || EPayment.TIDAK_LANCAR.equals(result2)) {
                        return EPayment.TIDAK_LANCAR;
                    } else {
                        return EPayment.LANCAR;
                    }
                }).orElse(EPayment.LANCAR))
                .orElse(EPayment.LANCAR);

        return DistributorResponse.builder()
                .id(distributor.getId())
                .belance(distributor.getBalance())
                .enabled(distributor.getUserCredential().isEnabled())
                .companyId(distributor.getCompanyId())
                .email(distributor.getUserCredential().getEmail())
                .pan(distributor.getPan())
                .address(distributor.getAddress())
                .phoneNumber(distributor.getPhoneNumber())
                .name(distributor.getName())
                .status(ePayment)
                .tagihan(tagihan)
                .build();
    }
}
