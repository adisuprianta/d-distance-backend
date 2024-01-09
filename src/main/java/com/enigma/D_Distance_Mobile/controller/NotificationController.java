package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.response.NotificationResponse;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.service.NotificationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/api/notification")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<?> getAllByUser(){
        List<NotificationResponse> notificationRespons = notificationService.getAllByUser();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all by user notification")
                .statusCode(HttpStatus.OK.value())
                .data(notificationRespons)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
