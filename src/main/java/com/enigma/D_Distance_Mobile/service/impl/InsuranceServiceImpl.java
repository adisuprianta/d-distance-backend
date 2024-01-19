package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EColorNotif;
import com.enigma.D_Distance_Mobile.constant.EInstallemnt;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.*;
import com.enigma.D_Distance_Mobile.dto.response.InsuranceResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.InsuranceRepository;
import com.enigma.D_Distance_Mobile.service.*;
import com.enigma.D_Distance_Mobile.util.ValidationUtil;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {
    private final EmailService emailService;
    private final OtpService otpService;
    private final InsuranceRepository insuranceRepository;
    private final MerchantService merchantService;
    private final FileService fileService;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final ValidationUtil validationUtil;

    @Value("${spring.mail.username}")
    private String formMail;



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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsuranceResponse create(NewInsuranceRequest request) {
        try{
            validationUtil.validate(request);

            OneTimePassword confirmationToken = otpService.findConfirmationToken(request.getOtp());
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserCredential userCredential = (UserCredential) authentication.getPrincipal();
            if (!confirmationToken.getUser().getId().equals(userCredential.getId())){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Otp is invalid");
            }
            Merchant merchant = merchantService.findByUser(confirmationToken.getUser());
            String ktp = fileService.createFile(request.getKtp());
            String siu = fileService.createFile(request.getSiu());
            String agunan = fileService.createFile(request.getAgunan());

            Insurance insurance = Insurance.builder()
                    .merchant(merchant)
                    .siu(siu)
                    .ktp(ktp)
                    .agunan(agunan)
                    .statusSurvey(EInstallemnt.DALAM_PROSES)
                    .waktuPengajuan(LocalDateTime.now())
                    .limitKredit(0L)
                    .build();
            insuranceRepository.saveAndFlush(insurance);

            ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                    .userCredential(userCredential)
                    .title("Permintaan pengajuan jaminan")
                    .eTopicActivity(ETopicActivity.INSURANCE)
                    .build();
            activityLogService.create(activityLogRequest);

            return mapToResponse(insurance);
        }catch (DataIntegrityViolationException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "admin already exist");
        }

    }

    @Override
    public List<Insurance> getByUser(Merchant merchant) {
        return insuranceRepository.findAllByMerchantAndStatusSurvey(merchant,EInstallemnt.DITERIMA);
    }

    @Override
    public Resource getKtp(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.urlImage(insurance.getKtp());
    }


    @Override
    public Resource getSiu(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.urlImage(insurance.getSiu());
    }

    @Override
    public Resource getAgunan(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.urlImage(insurance.getAgunan());
    }

    @Override
    public String getKtpMobile(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.fileContent(insurance.getKtp());
    }

    @Override
    public String getSiuMobile(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.fileContent(insurance.getSiu());
    }

    @Override
    public String getAgunanMobile(String id) {
        Insurance insurance = getInsurance(id);
        return fileService.fileContent(insurance.getAgunan());
    }

    @Transactional(readOnly = true)
    @Override
    public Page<InsuranceResponse> getAll(SearchRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());
        if (userCredential.getRole()== ERole.ROLE_MERCHANT){
            Merchant merchant = merchantService.findByUser(userCredential);
            Page<Insurance> insurances = insuranceRepository.findAllByMerchant(merchant,pageable);
            return insurances.map(this::mapToResponse);
        }

        Page<Insurance> insurances = insuranceRepository.findAll(pageable);
        return insurances.map(this::mapToResponse);
    }

    @Override
    public InsuranceResponse findById(String id) {
        Insurance insurance = getInsurance(id);
        return mapToResponse(insurance);
    }

    @Override
    public InsuranceResponse update(UpdateInsuranceRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();
        validationUtil.validate(request);

        Insurance insurance = getInsurance(request.getId());
        insurance.setStatusSurvey(request.getInstallemnt());
        insurance.setRejection(request.getRejection());
        insurance.setLimitKredit(request.getLimit());
        insuranceRepository.saveAndFlush(insurance);

        //create notif aplication
        EColorNotif eColorNotif = EColorNotif.YELLOW;
        if(insurance.getStatusSurvey() == EInstallemnt.DITERIMA){
            eColorNotif = EColorNotif.GREEN;
        } else if (insurance.getStatusSurvey() == EInstallemnt.DITOLAK){
            eColorNotif = EColorNotif.RED;
        } else if (insurance.getStatusSurvey() == EInstallemnt.ON_SURVEY){
            eColorNotif = EColorNotif.YELLOW;
        }
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .dateTime(LocalDateTime.now())
                .title("Pengajuan jaminan " + insurance.getStatusSurvey())
                .desc("Pengajuan jaminan " + insurance.getId() + " ke Danamon " + insurance.getStatusSurvey())
                .eColorNotif(eColorNotif)
                .build();
        notificationService.create(notificationRequest, insurance.getMerchant().getUserCredential());

        //Send notif email
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(formMail);
        mailMessage.setTo(insurance.getMerchant().getUserCredential().getEmail());
        mailMessage.setSubject("Pengajuan jaminan " + insurance.getStatusSurvey());
        mailMessage.setText("Pengajuan jaminan " + insurance.getId() + " ke Danamon " + insurance.getStatusSurvey());
        emailService.sendEmail(mailMessage);

        ActivityLogRequest activityLogRequest = ActivityLogRequest.builder()
                .userCredential(userCredential)
                .title("Persetujuan pengajuan jaminan")
                .eTopicActivity(ETopicActivity.INSURANCE)
                .build();
        activityLogService.create(activityLogRequest);

        return mapToResponse(insurance);
    }

    private Insurance getInsurance(String id) {
        return insuranceRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "insurance not found")
        );
    }

    private InsuranceResponse mapToResponse(Insurance insurance) {
        String ktp = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/ktp")
                .toUriString();
        String agunan = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/agunan")
                .toUriString();
        String siu = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/siu/mobile")
                .toUriString();
        String ktpMobile = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/ktp")
                .toUriString();
        String agunanMobile = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/agunan/mobile")
                .toUriString();
        String siuMobile = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/insurance/")
                .path(insurance.getId())
                .path("/siu/mobile")
                .toUriString();
        LocalDate date= insurance.getWaktuPengajuan().toLocalDate();
        return InsuranceResponse.builder()
                .id(insurance.getId())
                .urlAgunan(agunan)
                .urlSiu(siu)
                .urlKtp(ktp)
                .urlAgunanMobile(agunanMobile)
                .urlKtpMobile(ktpMobile)
                .urlSiuMobile(siuMobile)
                .date(date.toString())
                .status(insurance.getStatusSurvey().name())
                .nameStore(insurance.getMerchant().getName())
                .rejection(insurance.getRejection())
                .limit(insurance.getLimitKredit())
                .build();
    }
}
