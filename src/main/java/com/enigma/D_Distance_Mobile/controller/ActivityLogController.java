package com.enigma.D_Distance_Mobile.controller;

import com.enigma.D_Distance_Mobile.dto.response.ActivityLogResponse;
import com.enigma.D_Distance_Mobile.dto.response.CommonResponse;
import com.enigma.D_Distance_Mobile.dto.response.DistributorResponse;
import com.enigma.D_Distance_Mobile.service.ActivityLogService;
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
@RequestMapping("/api/activity-log")
public class ActivityLogController {
    private final ActivityLogService activityLogService;

    @GetMapping
    public ResponseEntity<?> getAllByUser(){
        List<ActivityLogResponse> activityLogResponses = activityLogService.getAllByUser();
        CommonResponse<?> response = CommonResponse.builder()
                .message("successfully get all by user activity log")
                .statusCode(HttpStatus.OK.value())
                .data(activityLogResponses)
                .build();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
