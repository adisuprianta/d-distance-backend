package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.constant.ETopicActivity;
import com.enigma.D_Distance_Mobile.dto.request.ActivityLogRequest;
import com.enigma.D_Distance_Mobile.dto.request.SearchRequest;
import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.*;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
import com.enigma.D_Distance_Mobile.service.AdminService;
import com.enigma.D_Distance_Mobile.service.DistributorService;
import com.enigma.D_Distance_Mobile.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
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
                .activity(request.getETopicActivity())
                .build();
        activityLogRepository.saveAndFlush(activityLog);

        return mapToResponse(activityLog);
    }

    @Override
    public Page<ActivityLogResponse> getAllByUser(SearchRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        Sort.Direction direction = Sort.Direction.fromString(request.getDirection());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), direction, request.getSortBy());

        if (userCredential.getRole() == ERole.ROLE_CREDIT_ANALYST) {
            Page<ActivityLog> activityLogs = activityLogRepository.findAllByActivity(ETopicActivity.INSURANCE, pageable);
            return activityLogs.map(this::mapToResponse);
        }

        Page<ActivityLog> activityLogs = activityLogRepository.findAll(pageable);
        return activityLogs.map(this::mapToResponse);
    }

    private ActivityLogResponse mapToResponse(ActivityLog activityLog) {
        String username = "";

        if (activityLog.getUserCredential().getRole() == ERole.ROLE_ADMIN) {
            Admin adminResponse = adminRepository.findAdminByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "admin not found")
            );
            username = adminResponse.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_DISTRIBUTOR) {
            Distributor distributorResponse = distributorRepository.findByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "distributor not found")
            );
            ;
            username = distributorResponse.getName();
        } else if (activityLog.getUserCredential().getRole() == ERole.ROLE_MERCHANT) {
            Merchant merchant = merchantRepository.findMerchantByUserCredential(activityLog.getUserCredential()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "merchant not found")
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
                .time(String.valueOf(Duration.between( activityLog.getDateTime(),LocalDateTime.now()).toMinutes()))
                .title(activityLog.getTitle())
                .build();
    }
}
