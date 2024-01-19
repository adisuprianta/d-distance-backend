package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.constant.EPayment;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.MerchantResponse;
import com.enigma.D_Distance_Mobile.dto.response.MerchantResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.repository.MerchantRepository;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
import com.enigma.D_Distance_Mobile.service.EmailService;
import com.enigma.D_Distance_Mobile.service.MerchantService;
import com.enigma.D_Distance_Mobile.service.OtpService;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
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
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchanServiceImpl implements MerchantService {
    private final ValidationUtil validationUtil;
    private final MerchantRepository merchantRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final OtpService otpService;
    private final EmailService emailService;
    private final BCryptUtil bCryptUtil;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    @Value("${spring.mail.username}")
    private String formMail;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Merchant save(Merchant merchant) {
        try {
            return merchantRepository.saveAndFlush(merchant);
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "phone number already exist");
        }
    }

    @Override
    public Merchant updateBalance(UserCredential userCredential, Double balance) {
        Merchant merchant = findByUser(userCredential);
        merchant.setBalance((long) (merchant.getBalance()-balance));
        return merchantRepository.save(merchant);
    }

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
    public MerchantResponse update(UpdateMerchantRequest request) {
        try {
            validationUtil.validate(request);
            Merchant merchant = merchantRepository.findById(request.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found"));
            merchant.setName(request.getName());
            merchant.setAddress(request.getAddress());
            merchant.setPhoneNumber(request.getPhoneNumber());
            merchant.setPan(request.getPan());
            merchantRepository.saveAndFlush(merchant);

            UserCredential userCredential = userCredentialRepository.findById(merchant.getUserCredential().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found"));
            userCredential.setISenabled(request.getEnabled());
            userCredential.setEmail(request.getEmail());
            userCredentialRepository.saveAndFlush(userCredential);

            return mapToResponse(merchant);
        }catch (DataIntegrityViolationException e) {
            log.error("Error update: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "data already exist");
        }
    }

    @Override
    public MerchantResponse updateByUser(UpdateUserMerchantRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Merchant merchant = findByUser(userCredential);

        try {
            validationUtil.validate(request);
            merchant.setName(request.getName());
            merchant.setAddress(request.getAddress());
            merchant.setPhoneNumber(request.getPhoneNumber());
            merchant.setPan(request.getPan());
            merchantRepository.saveAndFlush(merchant);

            userCredential.setEmail(request.getEmail());
            userCredentialRepository.saveAndFlush(userCredential);

            ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                    .userCredential(userCredential)
                    .title("Update profile")
                    .eTopicActivity(ETopicActivity.MERCHANT)
                    .build();
            activityLogService.create(activityLogRequest);

            return mapToResponse(merchant);
        }catch (DataIntegrityViolationException e) {
            log.error("Error update: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @Override
    public void changePassword(ChangePasswordMerchantRequest request) {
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
                .eTopicActivity(ETopicActivity.MERCHANT)
                .build();
        activityLogService.create(activityLogRequest);
    }

    @Override
    public void changePin(ChangePinMerchantRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        if(!passwordEncoder.matches(request.getOldPin(), userCredential.getPin())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"The old pin is not the same");
        }

        if(!request.getNewPin().equals(request.getConfirmPin())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New pin and confirm pin is not the same");
        }

        userCredential.setPin(bCryptUtil.hashPassword(request.getNewPin()));
        userCredentialRepository.save(userCredential);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Change pin")
                .eTopicActivity(ETopicActivity.MERCHANT)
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

    @Override
    public Page<MerchantResponse> findAll(SearchRequest request) {
        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage()-1,request.getSize(),direction,request.getSortBy());
        Page<Merchant> merchants = merchantRepository.findAll(pageable);
        return merchants.map(this::mapToResponse);
    }

    @Override
    public List<MerchantResponse> findAllByUserLogin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        if (!userCredential.getRole().equals(ERole.ROLE_DISTRIBUTOR)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"user cannot ge merchant");

        List<Merchant> merchantList = merchantRepository.findAll();
        List<Merchant> merchants = merchantList.stream()
                .filter(merchant ->
                        merchant.getInvoice().stream().anyMatch(invoice ->
                                invoice.getDistributor() != null &&
                                        invoice.getDistributor().getUserCredential().equals(userCredential)
                        )
                )
                .toList();
        return merchants.stream().map(this::mapToResponse).collect(Collectors.toList());

    }

    @Override
    public Merchant findByUser(UserCredential userCredential) {
        return merchantRepository.findMerchantByUserCredential(userCredential).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,"merchant not found")
        );
    }

    @Override
    // Get profil untuk pengguna login dengan role merchant
    public MerchantResponse getByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        Merchant merchant = merchantRepository.findMerchantByUserCredential(userCredential).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found")
        );

        return mapToResponse(merchant);
    }

    @Override
    public Merchant findById(String id) {
        return merchantRepository
                .findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found"));
    }

    public MerchantResponse getById(String id){
        Merchant merchant = merchantRepository
                .findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found"));
        return mapToResponse(merchant);
    }



    private MerchantResponse mapToResponse(Merchant merchant) {
        Long tagihan = Optional.ofNullable(merchant.getInsurance())
                .map(insurances -> insurances.stream().mapToLong(Insurance::getLimitKredit).sum())
                .orElse(0L);
//        EPayment status = distributor.getInvoice().stream().;

        EPayment ePayment = Optional.ofNullable(merchant.getInvoice())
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


        return MerchantResponse.builder()
                .id(merchant.getId())
                .email(merchant.getUserCredential().getEmail())
                .pan(merchant.getPan())
                .address(merchant.getAddress())
                .status(ePayment)
                .limit(tagihan)
                .phoneNumber(merchant.getPhoneNumber())
                .name(merchant.getName())
                .balance(merchant.getBalance())
                .enabled(merchant.getUserCredential().isEnabled())
                .build();
    }
}
