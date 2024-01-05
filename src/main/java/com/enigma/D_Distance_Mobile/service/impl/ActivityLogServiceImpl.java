package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.EColorNotif;
import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.dto.response.AdminResponse;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.entity.ActivityLog;
import com.enigma.D_Distance_Mobile.entity.Admin;
import com.enigma.D_Distance_Mobile.entity.Merchant;
import com.enigma.D_Distance_Mobile.entity.UserCredential;
import com.enigma.D_Distance_Mobile.repository.ActivityLogRepository;
import com.enigma.D_Distance_Mobile.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class ActivityLogServiceImpl implements ActivityLogService {
    private final AdminService adminService;
    private final DistributorService distributorService;
    private final MerchantService merchantService;
    private final CreditAnalystService creditAnalystService;
    private final ActivityLogRepository activityLogRepository;

    @Override
    public ActivityLogResponse create(ActivityLogRequest request, UserCredential userCredential) {
        ActivityLog activityLog = ActivityLog.builder()
                //User penerima notif
                .userCredential(userCredential)
                .dateTime(request.getDateTime())
                .title(request.getTitle())
                .description(request.getDesc())
                .eColorNotif(request.getEColorNotif())
                .build();
        activityLogRepository.saveAndFlush(activityLog);
        return mapToResponse(activityLog);
    }

    @Override
    public List<ActivityLogResponse> getAllByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        List<ActivityLog> activityLogs = activityLogRepository.findActivityLogByUserCredential(userCredential);
        return activityLogs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private ActivityLogResponse mapToResponse(ActivityLog activityLog){
        String username = "";

        if(activityLog.getUserCredential().getRole() == ERole.ROLE_ADMIN){
            AdminResponse adminResponse = adminService.getByUser();
            username = adminResponse.getName();
        } else if(activityLog.getUserCredential().getRole() == ERole.ROLE_DISTRIBUTOR){
            DistributorResponse distributorResponse = distributorService.getByUser();
            username = distributorResponse.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_MERCHANT) {
            Merchant merchant = merchantService.findByUser(activityLog.getUserCredential());
            username = merchant.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_CREDIT_ANALYST) {
            Merchant merchant = merchantService.findByUser(activityLog.getUserCredential());
            username = merchant.getName();
        }

        return ActivityLogResponse.builder()
                .id(activityLog.getId())
                .userId(activityLog.getUserCredential().getId())
                .userName(username)
                .dateTime(activityLog.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .title(activityLog.getTitle())
                .desc(activityLog.getDescription())
                .eColorNotif(activityLog.getEColorNotif())
                .build();
    }
}
