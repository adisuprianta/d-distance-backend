package com.enigma.D_Distance_Mobile.service.impl;

import com.enigma.D_Distance_Mobile.constant.ERole;
import com.enigma.D_Distance_Mobile.dto.request.NotificationRequest;
import com.enigma.D_Distance_Mobile.dto.response.NotificationResponse;
import com.enigma.D_Distance_Mobile.entity.*;
import com.enigma.D_Distance_Mobile.repository.NotificationRepository;
import com.enigma.D_Distance_Mobile.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    private final AdminService adminService;
    private final DistributorService distributorService;
    private final MerchantService merchantService;
    private final CreditAnalystService creditAnalystService;
    private final NotificationRepository notificationRepository;

    @Override
    public NotificationResponse create(NotificationRequest request, UserCredential userCredential) {
      log.info("info: "+userCredential.getId()+userCredential.getRole());
        Notification notification = Notification.builder()
                //User penerima notif
                .userCredential(userCredential)
                .dateTime(request.getDateTime())
                .title(request.getTitle())
                .description(request.getDesc())
                .eColorNotif(request.getEColorNotif())
                .build();
        notificationRepository.saveAndFlush(notification);
        return mapToResponse(notification);
    }

    @Override
    public List<NotificationResponse> getAllByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserCredential userCredential = (UserCredential) authentication.getPrincipal();

        List<Notification> notifications = notificationRepository.findActivityLogByUserCredential(userCredential);
        return notifications.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private NotificationResponse mapToResponse(Notification notification){
        String username = "";

        if(notification.getUserCredential().getRole() == ERole.ROLE_ADMIN){
            Admin adminResponse = adminService.findByUser(notification.getUserCredential());
            username = adminResponse.getName();
        } else if(notification.getUserCredential().getRole() == ERole.ROLE_DISTRIBUTOR){
            Distributor distributorResponse = distributorService.findByUser(notification.getUserCredential());
            username = distributorResponse.getName();
        } else if (notification.getUserCredential().getRole() == ERole.ROLE_MERCHANT) {
            Merchant merchant = merchantService.findByUser(notification.getUserCredential());
            username = merchant.getName();
        } else if (notification.getUserCredential().getRole() == ERole.ROLE_CREDIT_ANALYST) {
            Merchant merchant = merchantService.findByUser(notification.getUserCredential());
            username = merchant.getName();
        }

        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserCredential().getId())
                .userName(username)
                .dateTime(notification.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                .title(notification.getTitle())
                .desc(notification.getDescription())
                .eColorNotif(notification.getEColorNotif())
                .build();
    }
}
