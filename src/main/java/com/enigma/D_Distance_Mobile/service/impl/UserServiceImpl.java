package com.enigma.D_Distance_Mobile.service.impl;


import com.enigma.D_Distance_Mobile.dto.request.UpdateUserCredentialRequest;
import com.enigma.D_Distance_Mobile.dto.response.UserResponse;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.UserCredentialRepository;
import com.enigma.D_Distance_Mobile.security.BCryptUtil;
import com.enigma.D_Distance_Mobile.service.EmailService;
import com.enigma.D_Distance_Mobile.service.OtpService;
import com.enigma.D_Distance_Mobile.service.UserService;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserCredentialRepository userCredentialRepository;
    private final BCryptUtil bCryptUtil;
    private final EmailService emailService;
    private final ValidationUtil validationUtil;


    @Value("${spring.mail.username}")
    private String formMail;


    @Override
    public UserCredential loadUserByUserId(String id) {
        log.info("Start loadByUserId");
        UserCredential userCredential = userCredentialRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("invalid credential"));
        log.info("End loadByUserId");
        return userCredential;
    }

    @Override
    public UserResponse getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        return UserResponse.builder()
                .email(userCredential.getUsername())
                .role(userCredential.getRole().name())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserCredential create(UserCredential userCredential) {
        try{
            int length = 8;
            String password = generateRandomPassword(length);
            SimpleMailMessage mailMessage = new SimpleMailMessage();

            userCredential.setPassword(bCryptUtil.hashPassword(password));
            userCredentialRepository.saveAndFlush(userCredential);

            mailMessage.setFrom(formMail);
            mailMessage.setTo(userCredential.getEmail());
            mailMessage.setSubject("Welcome to DDistance! Your Account Information");
            mailMessage.setText("Welcome to DDistance! We are delighted to have you on board. Below are your account details:\n" +
                    "\n" +
                    "Email: "+userCredential.getEmail()+
                    "\n"+
                    "Password: "+password);
            emailService.sendEmail(mailMessage);
            return userCredential;
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "user already exist");
        }
    }

    @Override
    public UserCredential update(UpdateUserCredentialRequest request) {
        try{
            validationUtil.validate(request);
            UserCredential userCredential = findById(request.getId());
            userCredential.setISenabled(request.getEnabled());
            userCredential.setRole(request.getRole());
            userCredential.setEmail(request.getEmail());
            return userCredentialRepository.saveAndFlush(userCredential);
        }catch (DataIntegrityViolationException e) {
            log.error("Error createNew: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "user already exist");
        }

    }

    @Override
    public void delete(String id) {
        UserCredential userCredential = userCredentialRepository.findById(id).orElseThrow();
        userCredentialRepository.delete(userCredential);
    }

    private UserCredential findById(String id){
        return userCredentialRepository.findById(id).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found")
        );
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Start loadUserByUsername");
        UserCredential userCredential = userCredentialRepository.findByEmail(email).
                orElseThrow(() -> new UsernameNotFoundException("invalid credential"));
        log.info("End loadUserByUsername");

        return UserCredential.builder()
                .id(userCredential.getId())
                .email(userCredential.getUsername())
                .password(userCredential.getPassword())
                .role(userCredential.getRole())
                .iSenabled(userCredential.getISenabled())
                .build();
    }
    public static String generateRandomPassword(int length) {
        // Karakter yang akan digunakan dalam password
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";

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
}
