package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.*;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
import com.enigma.D_Distance_Mobile.service.AdminService;
import com.enigma.D_Distance_Mobile.service.DistributorService;
import com.enigma.D_Distance_Mobile.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityLogServiceImpl implements ActivityLogService {
    private final MerchantRepository merchantRepository;
    private final DistributorRepository distributorRepository;
    private final AdminRepository adminRepository;
    private final CreditAnalystRepository creditAnalystRepository;
    private final ActivityLogRepository activityLogRepository;

    @Override
    public ActivityLogResponse create(ActivityLogRequest request) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        ActivityLog activityLog = ActivityLog.builder()
                .userCredential(request.getUserCredential())
                .dateTime(LocalDateTime.now())
                .title(request.getTitle())
                .eTopicActivity(request.getETopicActivity())
                .build();
        activityLogRepository.saveAndFlush(activityLog);

        return mapToResponse(activityLog);
    }

    @Override
    public List<ActivityLogResponse> getAllByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        if(userCredential.getRole() == ERole.ROLE_CREDIT_ANALYST){
            List<ActivityLog> activityLogResponses = activityLogRepository.findAll();
            return activityLogResponses.stream().map(this::mapToResponse).collect(Collectors.toList());
        } else if (userCredential.getRole() == ERole.ROLE_ADMIN) {
            List<ActivityLog> activityLogResponses = activityLogRepository.findAll();
            return activityLogResponses.stream().filter(
                    activityLog -> activityLog.getETopicActivity() == ETopicActivity.INSURANCE
            ).map(this::mapToResponse).collect(Collectors.toList());
        }

        return null;
    }
    private ActivityLogResponse mapToResponse(ActivityLog activityLog){
        String username = "";

        if(activityLog.getUserCredential().getRole() == ERole.ROLE_ADMIN){
            Admin adminResponse = adminRepository.findAdminByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND,"admin not found")
            );
            username = adminResponse.getName();
        } else if(activityLog.getUserCredential().getRole() == ERole.ROLE_DISTRIBUTOR){
            Distributor distributorResponse = distributorRepository.findByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND,"distributor not found")
            );;
            username = distributorResponse.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_MERCHANT) {
            Merchant merchant = merchantRepository.findMerchantByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND,"merchant not found")
            );
            username = merchant.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_CREDIT_ANALYST) {
            CreditAnalyst creditAnalyst = creditAnalystRepository.findByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "credit analyst not found")
            );
            username = creditAnalyst.getName();
        }
        
        return ActivityLogResponse.builder()
            .id(activityLog.getId())
            .idUser(activityLog.getUserCredential().getId())
            .userName(username)
            .eRole(activityLog.getUserCredential().getRole())
            .dateTime(activityLog.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
            .title(activityLog.getTitle())
            .build();
    }
}
