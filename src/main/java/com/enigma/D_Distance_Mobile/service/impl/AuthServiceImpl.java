package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.LoginResponse;
import com.enigma.D_Distance_Mobile.dto.response.RegisterResponse;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.entity.OneTimePassword;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.security.JwtUtil;
import com.enigma.D_Distance_Mobile.service.*;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserCredentialRepository userCredentialRepository;
    private final BCryptUtil bCryptUtil;
    private final JwtUtil jwtUtil;
    private final ValidationUtil validationUtil;
    private final AuthenticationManager authenticationManager;
    private final MerchantService merchantService;
    private final OtpService otpService;
    private final EmailService emailService;
    private final AdminService adminService;
    private final ActivityLogService activityLogService;

    @Value("${app.d.distance.admin-email}")
    private String adminEmail;
    @Value("${app.d.distance.admin-password}")
    private String password;
    @Value("${server.host}")
    private String host;
    @Value("${server.port}")
    private String port;


    @Value("${spring.mail.username}")
    private String formMail;
    @PostConstruct
    private void init() {
        registerSuperAdmin(AuthRequest.builder()
                .email(adminEmail)
                .password(password)
                .name("admin")
                .build());
    }


    private void registerSuperAdmin(AuthRequest request) {
        log.info("Start registerSuperAdmin");
//        validationUtil.validate(request);
        Optional<UserCredential> username = userCredentialRepository.findByEmail(request.getEmail());

        if (username.isPresent()) return;

        UserCredential userCredential = UserCredential.builder()
                .email(request.getEmail().toLowerCase())
                .password(bCryptUtil.hashPassword(request.getPassword()))
                .role(ERole.ROLE_ADMIN)
                .iSenabled(true)
                .build();
        userCredentialRepository.saveAndFlush(userCredential);
        Admin admin = Admin.builder()
                .userCredential(userCredential)
                .name(request.getName())
                .build();
        adminService.createNew(admin);

        log.info("End registerSuperAdmin");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RegisterResponse registerMerchant(AuthRequest request) {
        try {
            validationUtil.validate(request);
            UserCredential userCredential = UserCredential.builder()
                    .email(request.getEmail().toLowerCase())
                    .pin(bCryptUtil.hashPassword(request.getPin()))
                    .password(bCryptUtil.hashPassword(request.getPassword()))
                    .role(ERole.ROLE_MERCHANT)
                    .iSenabled(false)
                    .build();
            userCredentialRepository.saveAndFlush(userCredential);

//            log.info("id user: "+userCredential.getId());
            Integer time = 24*60;
            String otp = otpService.createOtp(userCredential,time);

            String url = host+":"+port+"/api/auth/confirm-account";

            Merchant merchant = Merchant.builder()
                    .name(request.getName())
                    .userCredential(userCredential)
                    .address(request.getAddres())
                    .phoneNumber(request.getPhoneNumber())
                    .balance(1000000000000000L)
                    .pan(request.getPan())
                    .build();
            merchantService.save(merchant);
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(formMail);
            mailMessage.setTo(userCredential.getEmail());
            mailMessage.setSubject("Complete Registration!");
            mailMessage.setText("To confirm your account, please click here : "
                    + url+"?token=" + otp);
            emailService.sendEmail(mailMessage);
            return mapToResponse(userCredential);
        } catch (DataIntegrityViolationException e) {
            log.error("Error registerCustomer: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "user already exist");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RegisterResponse confirmEmail(String token) {
        OneTimePassword confirmationToken = otpService.findConfirmationToken(token);
        otpService.delete(confirmationToken.getId());
        UserCredential userCredential = userCredentialRepository.findByEmail(confirmationToken.getUser().getEmail()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found")
        );
        userCredential.setISenabled(true);
        userCredentialRepository.saveAndFlush(userCredential);
        return mapToResponse(userCredential);
    }
    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Start login");
        validationUtil.validate(request);
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail().toLowerCase(),
                request.getPassword()
        ));
        SecurityContextHolder.getContext().setAuthentication(authenticate);

        UserCredential user = (UserCredential) authenticate.getPrincipal();
        String token = jwtUtil.generateToken(user);
        log.info("End login");

        return LoginResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .build();
    }

    public static String generateRandom(int length, String tipe) {
        // Karakter yang akan digunakan dalam password
        String characters = "";
        if(tipe.equals("PASSWORD")){
            characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
        }else if (tipe.equals("PIN")){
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
    public void resetPasswordWeb(EmailRequest emailRequest) {
        validationUtil.validate(emailRequest);
        UserCredential userCredential = userCredentialRepository.findByEmail(emailRequest.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));

        String password = generateRandom(8, "PASSWORD");

        userCredential.setPassword(bCryptUtil.hashPassword(password));
        userCredentialRepository.save(userCredential);

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(userCredential.getEmail());
        mailMessage.setSubject("Welcome to DDistance! Your Account Information");
        mailMessage.setText("Welcome to DDistance! You have requested a password reset \n" +
                "Here is your default password: "+password);
        emailService.sendEmail(mailMessage);
    }

    @Override
    public void resetPasswordMobile(ResetPinPasswordRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());

        UserCredential userCredential = userCredentialRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));

        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        String generatePassword = generateRandom(8, "PASSWORD");
        userCredential.setPassword(bCryptUtil.hashPassword(generatePassword));
        userCredentialRepository.save(userCredential);

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(userCredential.getEmail());
        mailMessage.setSubject("Welcome to DDistance! Your Account Information");
        mailMessage.setText("Welcome to DDistance! You have requested a password reset \n" +
                "Here is your default password: "+generatePassword);
        emailService.sendEmail(mailMessage);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Reset password")
                .eTopicActivity(ETopicActivity.AUTH)
                .build();
        activityLogService.create(activityLogRequest);
    }

    @Override
    public void resetPinMobile(ResetPinPasswordRequest request) {
        validationUtil.validate(request);
        OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());

        UserCredential userCredential = userCredentialRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Email not found"));

        if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
        }

        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000);

        userCredential.setPin(bCryptUtil.hashPassword( String.valueOf(otpValue)));
        userCredentialRepository.save(userCredential);

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(userCredential.getEmail());
        mailMessage.setSubject("Welcome to DDistance! Your Account Information");
        mailMessage.setText("Welcome to DDistance! You have requested a pin reset \n" +
                "Here is your default pin: "+ otpValue);
        emailService.sendEmail(mailMessage);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Reset pin")
                .eTopicActivity(ETopicActivity.AUTH)
                .build();
        activityLogService.create(activityLogRequest);
    }

    @Override
    public String sendOtp(EmailRequest request) {
        UserCredential userCredential = userCredentialRepository.findByEmail(request.getEmail()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "email not registered")
        );
        Integer time = 5;
        String otp = otpService.createOtp(userCredential, time);
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(userCredential.getEmail());
        mailMessage.setSubject("This Is Otp");
        mailMessage.setText("Your OTP Insurance Request: "
                + otp);
        emailService.sendEmail(mailMessage);
        return userCredential.getEmail();
    }

    private RegisterResponse mapToResponse(UserCredential userCredential) {
        return RegisterResponse.builder()
                .email(userCredential.getEmail())
                .role(userCredential.getRole().name())
                .build();
    }
}
